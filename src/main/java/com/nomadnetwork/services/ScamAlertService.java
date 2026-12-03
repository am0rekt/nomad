package com.nomadnetwork.services;


import java.util.List;

import com.nomadnetwork.entity.ScamAlert;
import com.nomadnetwork.entity.ScamReport;

public interface ScamAlertService {

    ScamAlert createScamAlert(ScamAlert scamAlert);

    List<ScamAlert> getScamsByPlaceId(Long placeId);

    long countScamsByPlaceId(Long placeId);
    

ScamReport reportScam(Long scamId, String email, String reason);

void deleteScamAlert(Long scamId, String email);


}
