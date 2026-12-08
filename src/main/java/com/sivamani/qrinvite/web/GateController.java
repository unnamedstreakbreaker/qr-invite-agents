package com.sivamani.qrinvite.web;

import com.sivamani.qrinvite.core.CheckInService;
import org.springframework.web.bind.annotation.*;

/** Gate scanner endpoint (staff key required). Plain code: no LLM in the hot path. */
@RestController
@RequestMapping("/api/gate")
public class GateController {
    private final CheckInService checkIn;

    public GateController(CheckInService checkIn) {
        this.checkIn = checkIn;
    }

    public record ScanRequest(Long eventId, String code, String gate) {
    }

    @PostMapping("/checkin")
    public CheckInService.Result checkIn(@RequestBody ScanRequest req) {
        String gate = req.gate() == null || req.gate().isBlank() ? "Gate" : req.gate();
        return checkIn.checkIn(req.eventId(), req.code(), gate);
    }
}
