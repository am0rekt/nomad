
package com.nomadnetwork.controller;

import java.security.Principal;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import com.nomadnetwork.entity.ScamAlert;
import com.nomadnetwork.repository.ScamAlertRepository;
import com.nomadnetwork.services.ScamAlertService;

@Controller
@RequestMapping("/scams")
public class ScamAlertController {

    @Autowired
    private ScamAlertService scamAlertService;

    @Autowired
    private ScamAlertRepository scamAlertRepository;

    // Report a scam
    @PostMapping("/{id}/report")
    public String reportScam(
            @PathVariable Long id,
            @RequestParam String reason,
            Principal principal) {

        ScamAlert scam = scamAlertRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Scam not found"));

        Long placeId = scam.getPlace().getPlaceID();

        scamAlertService.reportScam(
                id, principal.getName(), reason);

        return "redirect:/places/" + placeId;
    }

    // Delete a scam
    @PostMapping("/{id}/delete")
    public String deleteScam(
            @PathVariable Long id,
            Principal principal) {

        ScamAlert scam = scamAlertRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Scam not found"));

        Long placeId = scam.getPlace().getPlaceID();

        scamAlertService.deleteScamAlert(
                id, principal.getName());

        return "redirect:/places/" + placeId;
    }
}
