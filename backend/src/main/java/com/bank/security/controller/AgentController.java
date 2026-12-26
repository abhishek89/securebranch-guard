package com.bank.security.controller;

import com.bank.security.agent.SecurityInvestigationAgent;
import com.bank.security.dto.InvestigationResponse;
import com.bank.security.service.AuthenticationHistoryService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/agent")
public class AgentController {
    private final SecurityInvestigationAgent agent;
    private final AuthenticationHistoryService history;

    public AgentController(SecurityInvestigationAgent a, AuthenticationHistoryService h) {
        agent = a;
        history = h;
    }

    @PostMapping("/investigate/{eventId}")
    public InvestigationResponse investigate(@PathVariable("eventId") String eventId) {
        history.requireEvent(eventId);
        return new InvestigationResponse(eventId,
                agent.investigate(eventId), "COMPLETED");
    }
}
