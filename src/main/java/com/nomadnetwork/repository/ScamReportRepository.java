package com.nomadnetwork.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.nomadnetwork.entity.ScamAlert;
import com.nomadnetwork.entity.ScamReport;
import com.nomadnetwork.entity.User;

public interface ScamReportRepository
        extends JpaRepository<ScamReport, Long> {

    boolean existsByScamAlertAndReportedBy(
            ScamAlert scamAlert, User reportedBy);

    List<ScamReport> findByScamAlert(ScamAlert scamAlert);

    List<ScamReport> findAllByOrderByReportedAtDesc();
}