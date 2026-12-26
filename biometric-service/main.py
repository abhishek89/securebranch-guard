import os
import re
import shutil
import tempfile
import time

from pathlib import Path
from typing import Annotated

from deepface import DeepFace
from fastapi import FastAPI, File, Form, HTTPException, UploadFile


app = FastAPI(
    title="SecureBranch-Guard Biometric Service",
    version="1.0.0"
)


@app.middleware("http")
async def log_request(request, call_next):
    print("\n" + "=" * 80)
    print("REQUEST RECEIVED")
    print("METHOD:", request.method)
    print("PATH:", request.url.path)
    print("CONTENT-TYPE:", request.headers.get("content-type"))
    print("CONTENT-LENGTH:", request.headers.get("content-length"))
    print("TRANSFER-ENCODING:", request.headers.get("transfer-encoding"))
    print("EXPECT:", request.headers.get("expect"))
    print("=" * 80)

    try:
        response = await call_next(request)

        print("RESPONSE STATUS:", response.status_code)
        print("=" * 80 + "\n")

        return response

    except Exception as e:
        print("UNHANDLED EXCEPTION:", str(e))
        raise


FACE_DIR = Path(os.getenv("FACE_STORE_DIR", "data/faces"))
FACE_DIR.mkdir(parents=True, exist_ok=True)

MODEL_NAME = os.getenv("DEEPFACE_MODEL", "Facenet512")
DETECTOR_BACKEND = os.getenv("DEEPFACE_DETECTOR", "opencv")
DISTANCE_METRIC = os.getenv("DEEPFACE_DISTANCE", "cosine")

MAX_FILE_SIZE = 5 * 1024 * 1024

ALLOWED_TYPES = {
    "image/jpeg",
    "image/png"
}


def validate_customer_id(customer_id: str) -> None:
    if not re.fullmatch(r"[A-Za-z0-9_-]{1,50}", customer_id):
        raise HTTPException(
            status_code=400,
            detail="customerId must contain only letters, numbers, underscore or hyphen"
        )


async def save_image(upload: UploadFile, path: Path) -> None:
    print("save_image()")
    print("filename =", upload.filename)
    print("content_type =", upload.content_type)

    if upload.content_type not in ALLOWED_TYPES:
        print("Invalid content type:", upload.content_type)
        raise HTTPException(
            status_code=415,
            detail="Only JPEG and PNG images are accepted"
        )

    data = await upload.read(MAX_FILE_SIZE + 1)

    print("Bytes received =", len(data))

    if not data:
        raise HTTPException(
            status_code=400,
            detail="Image is empty"
        )

    if len(data) > MAX_FILE_SIZE:
        raise HTTPException(
            status_code=413,
            detail="Image must be 5 MB or smaller"
        )

    path.write_bytes(data)


def require_one_face(path: Path) -> None:
    try:
        print("Calling DeepFace.extract_faces()")

        faces = DeepFace.extract_faces(
            img_path=str(path),
            detector_backend=DETECTOR_BACKEND,
            enforce_detection=True,
            align=True,
        )

        print("Faces detected =", len(faces))

        if len(faces) != 1:
            raise HTTPException(
                status_code=422,
                detail="Image must contain exactly one detectable face"
            )

    except HTTPException:
        raise

    except Exception as exc:
        print("VERIFY ERROR:", repr(exc))
        import traceback
        traceback.print_exc()

        raise HTTPException(
        status_code=422,
        detail="Biometric verification failed: {str(exc)}"
        ) from exc


@app.get("/health")
def health():
    return {
        "status": "UP",
        "service": "biometric-service",
        "model": MODEL_NAME
    }


@app.post("/api/biometric/register")
async def register_customer(
    customerId: Annotated[str, Form()],
    image: Annotated[UploadFile, File()],
):
    print("\nREGISTER ENDPOINT ENTERED")
    print("customerId =", customerId)
    print("filename =", image.filename)
    print("content_type =", image.content_type)

    validate_customer_id(customerId)

    suffix = ".png" if image.content_type == "image/png" else ".jpg"
    destination = FACE_DIR / f"{customerId}{suffix}"

    with tempfile.NamedTemporaryFile(
        suffix=suffix,
        delete=False
    ) as tmp:
        temp_path = Path(tmp.name)

    try:
        print("Saving uploaded image...")

        await save_image(image, temp_path)

        file_size = temp_path.stat().st_size
        print("Saved image size =", file_size)

        print("Before require_one_face()")
        require_one_face(temp_path)
        print("After require_one_face()")

        for old in FACE_DIR.glob(f"{customerId}.*"):
            if old.is_file():
                old.unlink()

        shutil.copyfile(temp_path, destination)

        print("Registration completed successfully")

        return {
            "customerId": customerId,
            "registered": True,
            "message": "Reference face registered locally"
        }

    except Exception as e:
        print("REGISTER ERROR:", type(e).__name__, str(e))
        raise

    finally:
        temp_path.unlink(missing_ok=True)


@app.post("/api/biometric/verify")
async def verify_customer(
    customerId: Annotated[str, Form()],
    image: Annotated[UploadFile, File()],
):
    validate_customer_id(customerId)

    references = list(FACE_DIR.glob(f"{customerId}.*"))

    if not references:
        raise HTTPException(
            status_code=404,
            detail="Customer face is not registered"
        )

    reference = references[0]

    suffix = ".png" if image.content_type == "image/png" else ".jpg"

    with tempfile.NamedTemporaryFile(
        suffix=suffix,
        delete=False
    ) as tmp:
        probe_path = Path(tmp.name)

    try:
        await save_image(image, probe_path)

        start = time.time()
        require_one_face(probe_path)
        print("extract_faces elapsed:", time.time() - start)
        print("Before verify")
        start = time.time()
        result = DeepFace.verify(
            img1_path=str(reference),
            img2_path=str(probe_path),
            model_name=MODEL_NAME,
            detector_backend=DETECTOR_BACKEND,
            distance_metric=DISTANCE_METRIC,
            enforce_detection=True,
            threshold=0.35
        )
        print(result)
        print("verify elapsed:", time.time() - start)
        print("After verify")

        verified = bool(result.get("verified", False))

        return {
            "customerId": customerId,
            "verified": verified,
            "distance": float(result["distance"]),
            "threshold": float(result["threshold"]),
            "model": MODEL_NAME,
            "message": (
                "Face match successful"
                if verified
                else "Face does not match"
            ),
        }

    except HTTPException:
        raise

    except Exception as exc:
        raise HTTPException(
            status_code=422,
            detail="Biometric verification could not be completed"
        ) from exc