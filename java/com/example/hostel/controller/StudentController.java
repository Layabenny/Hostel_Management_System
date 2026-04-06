package com.example.hostel.controller;

import com.example.hostel.entity.*;

import com.example.hostel.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpSession;

import java.io.File;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import com.example.hostel.service.HostelService;

import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.example.hostel.entity.DutyLeave;



@Controller
@RequestMapping("/student")
public class StudentController {
    
    @Autowired
    private StudentRepository studentRepository;
    
    @Autowired
    private VisitorRepository visitorRepository;
    
    @Autowired
    private PaymentRepository paymentRepository;
    
    @Autowired
    private FurnitureRepository furnitureRepository;
    
    @Autowired
    private MessRepository messRepository;
    
    @Autowired
    private ComplaintRepository complaintRepository;
    
    @Autowired
    private DutyLeaveRepository dutyLeaveRepository;
    
    @Autowired
    private InboxRepository inboxRepository;
    
    @GetMapping("/dashboard")
    public String dashboard(HttpSession session, Model model) {
        if (!isStudent(session)) return "redirect:/login";
        
        Long studentId = (Long) session.getAttribute("userId");
        Student student = studentRepository.findById(studentId).orElse(null);
        
        if (student != null) {
            model.addAttribute("student", student);
            
            // Get recent visitors
            List<Visitor> recentVisitors = visitorRepository.findByStudentStudentId(studentId);
            model.addAttribute("recentVisitors", recentVisitors.size() > 3 ? recentVisitors.subList(0, 3) : recentVisitors);
            
            // Get recent payments
            List<Payment> recentPayments = paymentRepository.findByStudentStudentIdOrderByPaymentDateDesc(studentId);
            model.addAttribute("recentPayments", recentPayments.size() > 3 ? recentPayments.subList(0, 3) : recentPayments);
            
            // Get total paid amount
            Double totalPaid = paymentRepository.getTotalPaidByStudent(studentId);
            model.addAttribute("totalPaid", totalPaid != null ? totalPaid : 0.0);
            
            // Get room furniture
            if (student.getRoom() != null) {
                List<Furniture> furniture = furnitureRepository.findByRoomRoomId(student.getRoom().getRoomId());
                model.addAttribute("furniture", furniture);
            }
                
            
         // 🔥 ADD THIS (IMPORTANT)
            List<InboxMessage> inboxMessages = inboxRepository.findAllByOrderByCreatedAtDesc();
            model.addAttribute("inboxMessages", inboxMessages);
            
        }
        
        model.addAttribute("userName", session.getAttribute("userName"));
        
        
        return "student-dashboard";
    }
    
    
    // Visitor Management
    @GetMapping("/visitors")
    public String visitors(HttpSession session, Model model) {
        if (!isStudent(session)) return "redirect:/login";
        
        Long studentId = (Long) session.getAttribute("userId");
        List<Visitor> visitors = visitorRepository.findByStudentStudentId(studentId);
        
        model.addAttribute("visitors", visitors);
        model.addAttribute("userName", session.getAttribute("userName"));
        return "student-visitors";
    }
    
    
    
    // Payment Management
    @GetMapping("/payments")
    public String payments(HttpSession session, Model model) {
        if (!isStudent(session)) return "redirect:/login";
        
        Long studentId = (Long) session.getAttribute("userId");
        Student student = studentRepository.findById(studentId).orElse(null);
        List<Payment> payments = paymentRepository.findByStudentStudentIdOrderByPaymentDateDesc(studentId);
        Double totalPaid = paymentRepository.getTotalPaidByStudent(studentId);
        
        model.addAttribute("student", student);
        model.addAttribute("payments", payments);
        model.addAttribute("totalPaid", totalPaid != null ? totalPaid : 0.0);
        model.addAttribute("userName", session.getAttribute("userName"));
        return "student-payments";
    }
    
    @GetMapping("/payments/make")
    public String showPaymentForm(HttpSession session, Model model) {
        if (!isStudent(session)) return "redirect:/login";
        
        Long studentId = (Long) session.getAttribute("userId");
        Student student = studentRepository.findById(studentId).orElse(null);

        if (student != null && student.getHostel() != null) {

            Hostel hostel = student.getHostel();

            double hostelFee = hostel.getHostelFee();
            double messFee = hostel.getMessFee();
            double cautionDeposit = hostel.getCautionDeposit();
            
            
            // ✅ SEND TO FRONTEND
            model.addAttribute("student", student);
            model.addAttribute("hostelFee", hostelFee);
            model.addAttribute("messFee", messFee);
            model.addAttribute("cautionDeposit", cautionDeposit);
            model.addAttribute("year", student.getYearOfStudy());
        }

        model.addAttribute("today", LocalDate.now().toString());
        model.addAttribute("userName", session.getAttribute("userName"));

        return "student-make-payment";
    }
    
    @PostMapping("/payments/process")
    public String processPayment(@RequestParam String paymentType,
                                @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate paymentDate,
                                HttpSession session) {

        Long studentId = (Long) session.getAttribute("userId");
        Student student = studentRepository.findById(studentId).orElse(null);

        if (student == null) {
            return "redirect:/login";
        }

        // 🔒 DATE VALIDATION
        if (paymentDate == null || !paymentDate.equals(LocalDate.now())) {
            return "redirect:/student/payments?error=invaliddate";
        }

        Hostel hostel = student.getHostel();

        if (hostel == null) {
            return "redirect:/student/payments?error=nohostel";
        }

        double amount = 0;

        if ("Hostel Fee".equals(paymentType)) {
            amount = hostel.getHostelFee();
        } else if ("Mess Fee".equals(paymentType)) {
            amount = hostel.getMessFee();
        } else if ("Caution Deposit".equals(paymentType)) {
            if (hostel.getCautionDeposit() > 0) {
                amount = hostel.getCautionDeposit();
            } else {
                return "redirect:/student/payments?error=invalidamount";
            }
        }
        if (amount <= 0) {
            return "redirect:/student/payments?error=invalidtype";
        }

        // ✅ SAVE PAYMENT
        Payment payment = new Payment(amount, LocalDate.now(), student, paymentType);
        payment.setStatus("PAID");

        paymentRepository.save(payment);

        return "redirect:/student/payments?success=true";
    }
    
    @GetMapping("/payments/receipt/{id}")
    public String viewReceipt(@PathVariable Long id, HttpSession session, Model model) {
        if (!isStudent(session)) return "redirect:/login";
        
        Payment payment = paymentRepository.findById(id).orElse(null);
        Long studentId = (Long) session.getAttribute("userId");
        
        // Verify the payment belongs to this student
        if (payment == null || !payment.getStudent().getStudentId().equals(studentId)) {
            return "redirect:/student/payments";
        }
        
        model.addAttribute("payment", payment);
        model.addAttribute("userName", session.getAttribute("userName"));
        return "student-payment-receipt";
    }
    
    // Furniture View
    @GetMapping("/furniture")
    public String furniture(HttpSession session, Model model) {
        if (!isStudent(session)) return "redirect:/login";
        
        Long studentId = (Long) session.getAttribute("userId");
        Student student = studentRepository.findById(studentId).orElse(null);
        
        if (student != null && student.getRoom() != null) {
            List<Furniture> furniture = furnitureRepository.findByRoomRoomId(student.getRoom().getRoomId());
            model.addAttribute("furniture", furniture);
        }
        
        model.addAttribute("student", student);
        model.addAttribute("userName", session.getAttribute("userName"));
        return "student-furniture";
    }
    
    // Mess Information
    @GetMapping("/mess")
    public String mess(HttpSession session, Model model) {
        if (!isStudent(session)) return "redirect:/login";
        
        Long studentId = (Long) session.getAttribute("userId");
        Student student = studentRepository.findById(studentId).orElse(null);
        
        if (student != null && student.getMess() != null) {
            model.addAttribute("mess", student.getMess());
        }
        
        model.addAttribute("userName", session.getAttribute("userName"));
        return "student-mess";
    }
    
    // Profile
    @GetMapping("/profile")
    public String profile(HttpSession session, Model model) {
        if (!isStudent(session)) return "redirect:/login";
        
        Long studentId = (Long) session.getAttribute("userId");
        Student student = studentRepository.findById(studentId).orElse(null);
        
        model.addAttribute("student", student);
        model.addAttribute("userName", session.getAttribute("userName"));
        return "student-profile";
    }
    
    @PostMapping("/profile/update")
    public String updateProfile(@RequestParam String fname,
                               @RequestParam String lname,
                               @RequestParam String mobNo,
                               @RequestParam String dept,
                               @RequestParam String yearOfStudy,
                               HttpSession session) {
        Long studentId = (Long) session.getAttribute("userId");
        Student student = studentRepository.findById(studentId).orElse(null);
        
        if (student != null) {
            student.setFname(fname);
            student.setLname(lname);
            student.setMobNo(mobNo);
            student.setDept(dept);
            student.setYearOfStudy(yearOfStudy);
            studentRepository.save(student);
            
            // Update session name
            session.setAttribute("userName", student.getFullName());
        }
        
        return "redirect:/student/profile";
    }
    
    private boolean isStudent(HttpSession session) {
        return session.getAttribute("userType") != null && 
               "STUDENT".equals(session.getAttribute("userType"));
    }
    
    //Complaints
    @GetMapping("/complaints")
    public String viewComplaints(HttpSession session, Model model) {

        Long studentId = (Long) session.getAttribute("userId");

        List<Complaint> complaints =
                complaintRepository.findByStudentStudentId(studentId);

        // 🔥 Count unread replies
        long unreadCount = complaints.stream()
                .filter(c -> c.getAdminReply() != null && !c.isReplySeen())
                .count();

        // 🔥 Mark as seen AFTER loading
        complaints.forEach(c -> {
            if (c.getAdminReply() != null) {
                c.setReplySeen(true);
            }
        });

        complaintRepository.saveAll(complaints);

        model.addAttribute("complaints", complaints);
        model.addAttribute("unreadCount", unreadCount);

        return "student-complaints";
    }
    
    
    @PostMapping("/complaints/save")
    public String saveComplaint(@RequestParam String message,
                                HttpSession session) {

        Long studentId = (Long) session.getAttribute("userId");
        Student student = studentRepository.findById(studentId).orElse(null);

        if (student == null) {
            return "redirect:/login";
        }

        if (message == null || message.trim().isEmpty()) {
            return "redirect:/student/complaints?error=empty";
        }

        Complaint complaint = new Complaint();
        complaint.setMessage(message);
        complaint.setStatus("OPEN");
        complaint.setStudent(student);
        complaint.setCreatedAt(LocalDateTime.now());

        complaintRepository.save(complaint);

        return "redirect:/student/complaints?success=true";
    }
    
 // ================= DUTY LEAVE =================

 // 📩 Show all duty leaves (student page)
    @GetMapping("/dutyleave")
    public String dutyLeavePage(HttpSession session, Model model) {

        if (!isStudent(session)) return "redirect:/login";

        Long studentId = (Long) session.getAttribute("userId");

        // ✅ FETCH student leaves
        List<DutyLeave> leaves = dutyLeaveRepository.findByStudent_StudentId(studentId);

        // latest first
        leaves.sort((a, b) -> b.getCreatedAt().compareTo(a.getCreatedAt()));

        model.addAttribute("leaves", leaves); // 🔥 VERY IMPORTANT
        model.addAttribute("userName", session.getAttribute("userName"));

        return "student-dutyleave";
    }


 // 📩 Submit duty leave
    @PostMapping("/dutyleave/submit")
    public String submitLeave(
            @RequestParam("reason") String reason,
            @RequestParam("file") MultipartFile file,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        if (!isStudent(session)) return "redirect:/login";

        Long studentId = (Long) session.getAttribute("userId");
        Student student = studentRepository.findById(studentId).orElse(null);

        if (student == null) return "redirect:/login";

        try {

            // ✅ PASTE YOUR NEW CODE HERE 👇

            if (reason == null || reason.trim().isEmpty()) {
                redirectAttributes.addFlashAttribute("errorMessage", "Reason required!");
                return "redirect:/student/dutyleave";
            }

            if (file == null || file.isEmpty()) {
                redirectAttributes.addFlashAttribute("errorMessage", "File required!");
                return "redirect:/student/dutyleave";
            }

            String uploadDir = System.getProperty("user.dir") 
                    + File.separator + "uploads" + File.separator;

            File dir = new File(uploadDir);
            if (!dir.exists()) dir.mkdirs();

            String original = file.getOriginalFilename().replaceAll("\\s+", "_");
            String fileName = System.currentTimeMillis() + "_" + original;

            File destination = new File(uploadDir + fileName);

            file.transferTo(destination);

            if (!destination.exists()) {
                throw new RuntimeException("File not saved!");
            }

            DutyLeave leave = new DutyLeave();
            leave.setReason(reason);
            leave.setFileName(fileName);
            leave.setStatus("PENDING");
            leave.setCreatedAt(LocalDateTime.now());
            leave.setStudent(student);

            DutyLeave saved = dutyLeaveRepository.save(leave);

            if (saved.getId() == null) {
                throw new RuntimeException("DB save failed!");
            }

            redirectAttributes.addFlashAttribute("successMessage", "✅ Duty Leave Submitted!");

        } catch (Exception e) {
            e.printStackTrace();
            redirectAttributes.addFlashAttribute("errorMessage", "❌ Upload failed!");
        }

        return "redirect:/student/dutyleave";
    }
    
 // ================= Inbox =================
    
    @GetMapping("/inbox")
    public String viewInbox(Model model, HttpSession session) {

        if (!isStudent(session)) return "redirect:/login";

        List<InboxMessage> messages =
                inboxRepository.findAllByOrderByCreatedAtDesc();

        model.addAttribute("messages", messages);

        return "student-inbox";
    }
    
    @GetMapping("/inbox/read/{id}")
    public String markAsRead(@PathVariable Long id, HttpSession session) {

        if (!isStudent(session)) return "redirect:/login";

        InboxMessage msg = inboxRepository.findById(id).orElse(null);

        if (msg != null) {
            msg.setReadStatus(true);
            inboxRepository.save(msg);
        }

        return "redirect:/student/inbox";
    }
       
   }