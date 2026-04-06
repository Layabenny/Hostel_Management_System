package com.example.hostel.controller;

import com.example.hostel.entity.Administrator;
import com.example.hostel.entity.Hostel;
import com.example.hostel.entity.Student;
import com.example.hostel.repository.AdministratorRepository;
import com.example.hostel.repository.HostelRepository;
import com.example.hostel.repository.StudentRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import javax.servlet.http.HttpSession;

@Controller
public class AuthController {
    
    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private StudentRepository studentRepository;

    @Autowired
    private AdministratorRepository administratorRepository;
    
    @Autowired
    private HostelRepository hostelRepository;

    // ================= REGISTER =================

    @GetMapping("/register")
    public String showRegisterForm(Model model) {

        List<Hostel> hostels = hostelRepository.findAll();

        System.out.println("HOSTELS SIZE: " + hostels.size());

        model.addAttribute("hostels", hostels);

        return "register";
    }
    
    
    @PostMapping("/register/student")
    public String registerStudent(
            @RequestParam String fname,
            @RequestParam String lname,
            @RequestParam String email,
            @RequestParam String mobNo,
            @RequestParam String gender,
            @RequestParam Long hostelId,
            @RequestParam String password,
            @RequestParam String dept,
            @RequestParam String yearOfStudy,
            Model model) {
    	
    	Hostel hostel = hostelRepository.findById(hostelId).orElse(null);

        // ✅ NAME VALIDATION
        if (!fname.matches("^[A-Za-z ]+$") || !lname.matches("^[A-Za-z ]+$")) {
            model.addAttribute("error", "Name must contain only alphabets");
            return "register";
        }

        // ✅ PHONE VALIDATION
        if (!mobNo.matches("\\d{10}")) {
            model.addAttribute("error", "Phone number must be 10 digits");
            return "register";
        }
        
        
        // ✅ PASSWORD VALIDATION
        if (!password.matches("^(?=.*[A-Za-z])(?=.*\\d)(?=.*[@$!%*#?&]).{8,}$")) {
            model.addAttribute("error", "Password must be 8+ chars with letters, numbers & symbols");
            return "register";
        }

        // ✅ EMAIL EXISTS
        if (studentRepository.existsByEmail(email)) {
            model.addAttribute("error", "Email already registered!");
            return "register";
        }

        // ✅ MOBILE EXISTS
        if (studentRepository.existsByMobNo(mobNo)) {
            model.addAttribute("error", "Mobile number already registered!");
            return "register";
        }

        // ✅ PASSWORD ENCRYPTION
        String encodedPassword = passwordEncoder.encode(password);

        Student student = new Student(fname, lname, mobNo, email, encodedPassword);
        student.setDept(dept);
        student.setYearOfStudy(yearOfStudy);
        
        student.setHostel(hostel);

        studentRepository.save(student);

        model.addAttribute("message", "Registration successful! Please login.");
        return "login";
    }

    // ================= ADMIN REGISTER =================

    @PostMapping("/register/admin")
    public String registerAdmin(
            @RequestParam String fname,
            @RequestParam String lname,
            @RequestParam String email,
            @RequestParam String mobNo,
            @RequestParam String password,
            Model model) {

        // ✅ NAME VALIDATION
        if (!fname.matches("^[A-Za-z ]+$") || !lname.matches("^[A-Za-z ]+$")) {
            model.addAttribute("error", "Name must contain only alphabets");
            return "register";
        }

        // ✅ PHONE VALIDATION
        if (!mobNo.matches("\\d{10}")) {
            model.addAttribute("error", "Phone number must be 10 digits");
            return "register";
        }

        // ✅ PASSWORD VALIDATION
        if (!password.matches("^(?=.*[A-Za-z])(?=.*\\d)(?=.*[@$!%*#?&]).{8,}$")) {
            model.addAttribute("error", "Weak password!");
            return "register";
        }

        // ✅ EMAIL EXISTS
        if (administratorRepository.existsByEmail(email)) {
            model.addAttribute("error", "Email already registered!");
            return "register";
        }

        // ✅ MOBILE EXISTS
        if (administratorRepository.existsByMobNo(mobNo)) {
            model.addAttribute("error", "Mobile number already registered!");
            return "register";
        }

        // ✅ PASSWORD ENCRYPTION
        String encodedPassword = passwordEncoder.encode(password);

        Administrator admin = new Administrator(fname, lname, mobNo, email, encodedPassword);
        administratorRepository.save(admin);

        model.addAttribute("message", "Registration successful! Please login.");
        return "login";
    }

    // ================= LOGIN =================

    @GetMapping("/login")
    public String showLoginForm() {
        return "login";
    }

    @PostMapping("/login")
    public String processLogin(
            @RequestParam String email,
            @RequestParam String password,
            @RequestParam String userType,
            HttpSession session,
            Model model) {

        if ("student".equals(userType)) {
        	Student student = studentRepository.findByEmail(email);

        	if (student != null && passwordEncoder.matches(password, student.getPassword())) {
        	    session.setAttribute("userId", student.getStudentId());
        	    session.setAttribute("userName", student.getFullName());
        	    session.setAttribute("userType", "STUDENT");
        	    return "redirect:/student/dashboard";
        	}
        }

        else if ("admin".equals(userType)) {
        	Administrator admin = administratorRepository.findByEmail(email);

        	if (admin != null && passwordEncoder.matches(password, admin.getPassword())) {
        	    session.setAttribute("userId", admin.getAdminId());
        	    session.setAttribute("userName", admin.getFullName());
        	    session.setAttribute("userType", "ADMIN");
        	    return "redirect:/admin/dashboard";
        	}
        }

        model.addAttribute("error", "Invalid email or password");
        return "login";
    }

    // ================= LOGOUT =================

    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/";
    }

    // ================= FORGOT PASSWORD =================

    @GetMapping("/forgot-password")
    public String forgotPasswordPage() {
        return "forgot-password";
    }

    @PostMapping("/forgot-password")
    public String processForgotPassword(@RequestParam String email, Model model) {

        Student student = studentRepository.findByEmail(email);

        if (student == null) {
            model.addAttribute("error", "Email not found");
            return "forgot-password";
        }

        model.addAttribute("studentId", student.getStudentId());
        return "reset-password";
    }

    @PostMapping("/reset-password")
    public String resetPassword(@RequestParam Long studentId,
                               @RequestParam String newPassword,
                               Model model) {

        // ✅ PASSWORD VALIDATION
        if (!newPassword.matches("^(?=.*[A-Za-z])(?=.*\\d)(?=.*[@$!%*#?&]).{8,}$")) {
            model.addAttribute("error", "Weak password!");
            model.addAttribute("studentId", studentId);
            return "reset-password";
        }

        Student student = studentRepository.findById(studentId).orElse(null);

        if (student != null) {
            // ✅ ENCRYPT NEW PASSWORD
            student.setPassword(passwordEncoder.encode(newPassword));
            studentRepository.save(student);
        }

        return "redirect:/login?reset=success";
    }
}