package com.nomadnetwork.services;


import java.time.LocalDateTime;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.nomadnetwork.entity.ScamAlert;
import com.nomadnetwork.repository.ScamAlertRepository;
import com.nomadnetwork.services.ScamAlertService;
import com.nomadnetwork.entity.ScamAlert;
import com.nomadnetwork.entity.ScamReport;
import com.nomadnetwork.entity.User;
import com.nomadnetwork.enums.Role;
import com.nomadnetwork.repository.ScamAlertRepository;
import com.nomadnetwork.repository.ScamReportRepository;
import com.nomadnetwork.services.UserService;

@Service
public class ScamAlertServiceImpl implements ScamAlertService {

    @Autowired
    private ScamAlertRepository scamAlertRepository;
    
    @Autowired
    private ScamReportRepository scamReportRepository;

    @Autowired
    private UserService userService;
    @Override
    public ScamAlert createScamAlert(ScamAlert scamAlert) {
        scamAlert.setCreatedAt(LocalDateTime.now());
        return scamAlertRepository.save(scamAlert);
    }

    @Override
    public List<ScamAlert> getScamsByPlaceId(Long placeId) {
        return scamAlertRepository.findByPlace_PlaceIDOrderByCreatedAtDesc(placeId);
    }

    @Override
    public long countScamsByPlaceId(Long placeId) {
        return scamAlertRepository.countByPlace_PlaceID(placeId);
    }
    

@Override
public ScamReport reportScam(Long scamId, String email, String reason) {

    ScamAlert scam = scamAlertRepository.findById(scamId)
            .orElseThrow(() -> new RuntimeException("Scam not found"));

    User user = userService.findByEmail(email);

    if (scam.getCreatedBy().getUserID() == user.getUserID()) {
        throw new RuntimeException("You cannot report your own scam alert");
    }

    if (scamReportRepository.existsByScamAlertAndReportedBy(scam, user)) {
        throw new RuntimeException("You have already reported this scam");
    }

    ScamReport report = new ScamReport();
    report.setScamAlert(scam);
    report.setReportedBy(user);
    report.setReason(reason);

    return scamReportRepository.save(report);
}

@Override
public void deleteScamAlert(Long scamId, String email) {

    ScamAlert scam = scamAlertRepository.findById(scamId)
            .orElseThrow(() -> new RuntimeException("Scam not found"));

    User user = userService.findByEmail(email);

    boolean isAdmin = user.getRole() == Role.ADMIN;

    boolean isCreator =
            scam.getCreatedBy().getUserID() == user.getUserID();

    if (!isAdmin && !isCreator) {
        throw new RuntimeException(
                "You are not allowed to delete this scam");
    }

    scamReportRepository.deleteAll(
            scamReportRepository.findByScamAlert(scam)
    );

    scamAlertRepository.delete(scam);
}

    
    
}
