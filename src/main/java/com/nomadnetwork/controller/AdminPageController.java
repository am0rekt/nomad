package com.nomadnetwork.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.nomadnetwork.entity.Place;
import com.nomadnetwork.entity.Post;
import com.nomadnetwork.entity.Report;
import com.nomadnetwork.entity.ScamAlert;
import com.nomadnetwork.repository.PlaceRepo;
import com.nomadnetwork.repository.ReportRepository;
import com.nomadnetwork.repository.ScamAlertRepository;
import com.nomadnetwork.repository.UserRepos;
import com.nomadnetwork.services.AdminService;
import com.nomadnetwork.services.DashboardService;
import com.nomadnetwork.services.PostService;
import com.nomadnetwork.services.ReportService;
import com.nomadnetwork.entity.ScamReport;
import com.nomadnetwork.repository.ScamReportRepository;

@Controller
@RequestMapping("/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminPageController {
	

    private final DashboardService dashboardService;

    public AdminPageController(DashboardService dashboardService,PlaceRepo placeRepository) {
        this.dashboardService = dashboardService;
        this.placeRepository = placeRepository;
    }
	
	@Autowired
    private AdminService adminService;
	@Autowired
    private ReportRepository reportRepository;
	@Autowired
    private PostService postService;
	@Autowired
	private ReportService reportService;
	private final PlaceRepo placeRepository;
	@Autowired UserRepos userRepository;
	
	@Autowired
	private ScamAlertRepository scamAlertRepository;
	@Autowired
	private ScamReportRepository scamReportRepository;
	
	
	@GetMapping("/dashboard")
    public String adminDashboard(Model model) {
		
		 model.addAttribute("userCount", dashboardService.getUserCount());
	     model.addAttribute("postCount", dashboardService.getPostCount());
	     model.addAttribute("placeCount", dashboardService.getPlaceCount());
	     model.addAttribute("reportCount", dashboardService.getReportCount());
	     model.addAttribute("recentPosts", adminService.getRecentPosts());
	     long scamCount = scamAlertRepository.count();
	     long reportCount = reportRepository.count(); // if you already have this

	     model.addAttribute("scamCount", scamCount);
	     model.addAttribute("reportCount", reportCount);

	     
	     model.addAttribute("reportsCount", reportService.getReportCount());
	     model.addAttribute("reports", reportService.getAllReports());
	     long scamReportCount = scamReportRepository.count();
	     model.addAttribute("scamReportCount", scamReportCount);
	     
        return "admin/dashboard";
    }

    @GetMapping("/users")
    public String users(Model model) {
    	model.addAttribute("users", adminService.getAllUsers());
        return "admin/users";
    }
    
    @PostMapping("/users/{id}/role")
    public String changeRole(@PathVariable Long id,
                             @RequestParam String role) {
        adminService.changeUserRole(id, role);
        return "redirect:/admin/users";
    }

    @GetMapping("/posts")
    public String posts(Model model) {
    	model.addAttribute("posts", adminService.getAllPosts());
        return "admin/posts";
    }
    
    @GetMapping("/posts/delete/{id}")
    public String deletePost(@PathVariable Long id) {
        adminService.deletePost(id);
        return "redirect:/admin/posts";
    }
    
    @GetMapping("/places")
    public String getAllPlaces(Model model) {
        model.addAttribute("places", placeRepository.findAll());
        return "admin/place";
    }

    
    @PostMapping("/places/{id}/update")
    public String updatePlace(@PathVariable Long id,
                              @RequestParam String description,
                              @RequestParam(required = false) Double latitude,
                              @RequestParam(required = false) Double longitude,
                              @RequestParam String city,
                              @RequestParam String country) {

        Place place = placeRepository.findById(id).orElseThrow();

        place.setDescription(description);
        place.setLatitude(latitude);
        place.setLongitude(longitude);
        place.setCity(city);
        place.setCountry(country);

        placeRepository.save(place);

        return "redirect:/admin/places";
    }


    @GetMapping("/scams")
    public String viewScams(Model model) {

        List<ScamAlert> scams = scamAlertRepository.findAll();
        model.addAttribute("scams", scams);

        return "admin/scams";
    }
    
    @PostMapping("/scam/delete/{id}")
    public String deleteScam(@PathVariable Long id) {
        scamAlertRepository.deleteById(id);
        return "redirect:/admin/scams";
    }
    
    @GetMapping("/reports")
    public String viewReports(Model model) {

        List<Object[]> reports = reportRepository.findReportedPostsWithCount();

        model.addAttribute("reports", reports);

        return "admin/reports";
    }
    
    @PostMapping("/posts/{id}/delete")
    public String deleteReportedPost(@PathVariable Long id) {

        postService.deletePostByAdmin(id);
        return "redirect:/admin/reports";
    }
    
    @PostMapping("/posts/{id}/clear-reports")
    public String clearReports(@PathVariable Long id) {

        Post post = postService.getPostEntityById(id);
        List<Report> reports = reportRepository.findByPost(post);

        reportRepository.deleteAll(reports);

        return "redirect:/admin/reports";
    }
    
    @PostMapping("/delete-user/{id}")
    public String deleteUser(@PathVariable Long id) {

        if (userRepository.existsById(id)) {
            userRepository.deleteById(id);
        }

        return "redirect:/admin/users";
    }
    
    @GetMapping("/scam-reports")
    public String viewScamReports(Model model) {

        List<ScamReport> reports =
                scamReportRepository.findAllByOrderByReportedAtDesc();

        model.addAttribute("scamReports", reports);

        return "admin/scam-reports";
    }
    
    @PostMapping("/scam-reports/{id}/dismiss")
    public String dismissScamReport(@PathVariable Long id) {

        scamReportRepository.deleteById(id);

        return "redirect:/admin/scam-reports";
    }
    
    @PostMapping("/scam-reports/{id}/delete-scam")
    public String deleteReportedScam(@PathVariable Long id) {

        ScamReport report = scamReportRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Report not found"));

        ScamAlert scam = report.getScamAlert();

        scamReportRepository.deleteAll(
                scamReportRepository.findByScamAlert(scam));

        scamAlertRepository.delete(scam);

        return "redirect:/admin/scam-reports";
    }
}

