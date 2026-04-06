package com.example.hostel.controller;
import java.util.*;
import com.example.hostel.entity.*;

import com.example.hostel.repository.*;
import com.example.hostel.service.HostelService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpSession;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.util.ArrayList;
import java.util.ArrayList;
@Controller
@RequestMapping("/admin")
public class AdminController {

    @Autowired private AdministratorRepository adminRepository;
    @Autowired private HostelRepository hostelRepository;
    @Autowired private RoomRepository roomRepository;
    @Autowired private StudentRepository studentRepository;
    @Autowired private MessRepository messRepository;
    @Autowired private PaymentRepository paymentRepository;
    @Autowired private VisitorRepository visitorRepository;
    @Autowired private FurnitureRepository furnitureRepository;
    @Autowired private HostelService hostelService;
    
    @Autowired
    private DutyLeaveRepository dutyLeaveRepository;
    
    @Autowired
    private ComplaintRepository complaintRepository;
    
    @Autowired
    private InboxRepository inboxRepository;

    // ================= DASHBOARD =================
    @GetMapping("/dashboard")
    public String dashboard(HttpSession session, Model model) {
        if (!isAdmin(session)) return "redirect:/login";

        model.addAttribute("totalHostels", hostelRepository.count());
        model.addAttribute("totalStudents", studentRepository.count());
        model.addAttribute("totalRooms", roomRepository.count());
        model.addAttribute("totalPayments", paymentRepository.count());
        model.addAttribute("userName", session.getAttribute("userName"));

        return "admin-dashboard";
    }

    // ================= HOSTELS =================
    @GetMapping("/hostels")
    public String hostels(HttpSession session, Model model) {
        if (!isAdmin(session)) return "redirect:/login";

        List<Hostel> hostels = hostelRepository.findAll();

        // 🔥 FORCE UPDATE COUNTS
        for (Hostel h : hostels) {
            hostelService.updateCounts(h.getHostelId());
        }

        model.addAttribute("hostels", hostelRepository.findAll());
        return "admin-hostels";
    }

    @PostMapping("/hostel/add")
    public String addHostel(@RequestParam String hostelName,
                           
                            HttpSession session) {

        Long adminId = (Long) session.getAttribute("userId");
        Administrator admin = adminRepository.findById(adminId).orElse(null);

        if (admin != null) {

            Hostel hostel = new Hostel(hostelName, admin);

            // 🔥 SET FEES BASED ON NAME
            if (hostelName.equalsIgnoreCase("International Hostel")) {
                hostel.setHostelFee(100000);
                hostel.setMessFee(5000);
                hostel.setCautionDeposit(50000);
            } else {
                hostel.setHostelFee(50000);
                hostel.setMessFee(2500);
                hostel.setCautionDeposit(10000);
            }

            hostelRepository.save(hostel);
        }

        return "redirect:/admin/hostels";
    }

    // ================= ROOMS =================
    @GetMapping("/rooms")
    public String rooms(Model model, HttpSession session) {
        if (!isAdmin(session)) return "redirect:/login";

        List<Room> rooms = roomRepository.findAll();

        for (Room room : rooms) {
            room.setOccupied(studentRepository.findByRoomRoomId(room.getRoomId()).size());
        }

        model.addAttribute("rooms", rooms);
        model.addAttribute("hostels", hostelRepository.findAll());
        return "admin-rooms";
    }

    @PostMapping("/room/add")
    public String addRoom(@RequestParam String roomNumber,
                          @RequestParam Long hostelId,
                          @RequestParam Integer capacity) {

        Hostel hostel = hostelRepository.findById(hostelId).orElse(null);

        if (hostel != null) {
            Room room = new Room(roomNumber, hostel, capacity);
            roomRepository.save(room);

            // AUTO FURNITURE
            furnitureRepository.save(new Furniture("Bed", room, capacity));
            furnitureRepository.save(new Furniture("Table", room, capacity));
            furnitureRepository.save(new Furniture("Chair", room, capacity));

            hostelService.updateCounts(hostelId);
        }

        return "redirect:/admin/rooms";
    }

    // ================= STUDENTS =================
    @GetMapping("/students")
    public String students(Model model, HttpSession session) {
        if (!isAdmin(session)) return "redirect:/login";

        model.addAttribute("students", studentRepository.findAll());
        return "admin-students";
    }
    
    @GetMapping("/students/edit/{id}")
    public String editStudent(@PathVariable Long id, Model model, HttpSession session) {

        if (!isAdmin(session)) return "redirect:/login";

        Student student = studentRepository.findById(id).orElse(null);
        
        if (student == null) {
        return "redirect:/admin/students";
    }
        
     // 🔥 FIX: ensure hostel is not null
        if (student.getHostel() == null && student.getRoom() != null) {
            student.setHostel(student.getRoom().getHostel());
        }

        

        List<Room> rooms = roomRepository
                .findByHostelHostelId(student.getHostel().getHostelId());

        List<Mess> messes = messRepository
                .findByHostelHostelId(student.getHostel().getHostelId());

        // ✅ FIX: calculate occupied properly
        for (Room room : rooms) {
            int count = studentRepository.findByRoomRoomId(room.getRoomId()).size();
            room.setOccupied(count);
        }

        model.addAttribute("student", student);
        model.addAttribute("rooms", rooms);
        model.addAttribute("messes", messes);
        //model.addAttribute("hostels", hostelRepository.findAll());

        return "admin-student-edit"; // MUST match HTML filename
    }
    
    @PostMapping("/students/update")
    public String updateStudent(@RequestParam Long studentId,
                                @RequestParam Long roomId,
                                @RequestParam Long messId) {

        Student student = studentRepository.findById(studentId).orElse(null);
        Room newRoom = roomRepository.findById(roomId).orElse(null);
        Mess mess = messRepository.findById(messId).orElse(null);

        if (student == null || newRoom == null || mess == null) {
            return "redirect:/admin/students?error=data";
        }

        // ✅ CORRECT occupancy check (REAL DATA)
        int occupied = studentRepository.findByRoomRoomId(newRoom.getRoomId()).size();

        // ✅ If student already in same room, don't count twice
        if (student.getRoom() != null &&
            student.getRoom().getRoomId().equals(newRoom.getRoomId())) {
            occupied--; // exclude current student
        }

        if (occupied >= newRoom.getCapacity()) {
            return "redirect:/admin/students?error=roomfull";
        }

        // ❌ Mess mismatch
        if (!mess.getHostel().getHostelId().equals(newRoom.getHostel().getHostelId())) {
            return "redirect:/admin/students?error=wrongmess";
        }

        // ✅ Assign new values
        student.setRoom(newRoom);
        student.setHostel(newRoom.getHostel());
        student.setMess(mess);

        studentRepository.save(student);

        // ✅ Update hostel counts
        hostelService.updateCounts(newRoom.getHostel().getHostelId());

        return "redirect:/admin/students";
    }
    
    @GetMapping("/students/view/{id}")
    public String viewStudent(@PathVariable Long id, Model model, HttpSession session) {
        if (!isAdmin(session)) return "redirect:/login";

        Student student = studentRepository.findById(id).orElse(null);

        if (student == null) {
            return "redirect:/admin/students";
        }

        model.addAttribute("student", student);
        model.addAttribute("userName", session.getAttribute("userName"));

        return "admin-student-view"; // your HTML name
    }

    // ================= MESSES =================
    @GetMapping("/messes")
    public String messes(Model model, HttpSession session) {
        if (!isAdmin(session)) return "redirect:/login";

        model.addAttribute("messes", messRepository.findAll());
        model.addAttribute("hostels", hostelRepository.findAll());
        return "admin-messes"; // ⚠️ MUST EXIST
    }

    @PostMapping("/mess/add")
    public String addMess(@RequestParam String messName, @RequestParam Long hostelId) {
        Hostel hostel = hostelRepository.findById(hostelId).orElse(null);

        if (hostel != null) {
            messRepository.save(new Mess(messName, hostel));
        }

        return "redirect:/admin/messes";
    }

    // ================= PAYMENTS =================
    @GetMapping("/payments")
    public String payments(
            @RequestParam(required = false) String fromDate,
            @RequestParam(required = false) String toDate,
            @RequestParam(required = false) String paymentType,
            Model model,
            HttpSession session) {

        if (!isAdmin(session)) return "redirect:/login";

        List<Payment> payments = paymentRepository.findAll();

        // ✅ FILTER LOGIC
        if (fromDate != null && !fromDate.isEmpty()) {
            LocalDate from = LocalDate.parse(fromDate);
            payments.removeIf(p -> p.getPaymentDate().isBefore(from));
        }

        if (toDate != null && !toDate.isEmpty()) {
            LocalDate to = LocalDate.parse(toDate);
            payments.removeIf(p -> p.getPaymentDate().isAfter(to));
        }

        if (paymentType != null && !paymentType.isEmpty()) {
            payments.removeIf(p -> !p.getPaymentType().equalsIgnoreCase(paymentType));
        }

        // ✅ CALCULATIONS
        double totalAmount = payments.stream()
                .mapToDouble(Payment::getAmount)
                .sum();

        long paidCount = payments.stream()
                .filter(p -> "PAID".equalsIgnoreCase(p.getStatus()))
                .count();

        model.addAttribute("payments", payments);
        model.addAttribute("totalAmount", totalAmount);
        model.addAttribute("paidCount", paidCount);
        model.addAttribute("userName", session.getAttribute("userName"));

        return "admin-payments";
    }
    
    @GetMapping("/payments/student/{id}")
    public String viewStudentPayments(@PathVariable Long id, Model model, HttpSession session) {
        
        if (!isAdmin(session)) return "redirect:/login";

        // 🔹 Get student
        Student student = studentRepository.findById(id).orElse(null);

        if (student == null) {
            return "redirect:/admin/payments";
        }

        // 🔹 Get payments of that student
        List<Payment> payments = paymentRepository
                .findByStudentStudentIdOrderByPaymentDateDesc(id);

        // 🔹 Send to UI
        model.addAttribute("student", student);
        model.addAttribute("payments", payments);
        model.addAttribute("userName", session.getAttribute("userName"));

        return "admin-student-payments"; // ⚠️ make sure this HTML exists
    }

    // ================= VISITORS =================
    @GetMapping("/visitors")
    public String visitors(Model model, HttpSession session) {
        if (!isAdmin(session)) return "redirect:/login";

        model.addAttribute("visitors", visitorRepository.findAll());
        return "admin-visitors";
    }

    @PostMapping("/visitor/add")
    public String addVisitor(@RequestParam String visitorName,
                             @RequestParam String purpose,
                             @RequestParam Long studentId) {

        Student student = studentRepository.findById(studentId).orElse(null);

        if (student != null) {
            Visitor visitor = new Visitor(visitorName, LocalDate.now(), LocalTime.now(), student);
            visitor.setPurpose(purpose);
            visitorRepository.save(visitor);
        }

        return "redirect:/admin/visitors";
    }
    
    @PostMapping("/visitor/checkout/{id}")
    public String checkoutVisitor(@PathVariable Long id, HttpSession session) {

        if (!isAdmin(session)) return "redirect:/login";

        Visitor visitor = visitorRepository.findById(id).orElse(null);

        if (visitor != null && visitor.getOutTime() == null) {
            visitor.setOutTime(java.time.LocalTime.now());
            visitorRepository.save(visitor);
        }

        return "redirect:/admin/visitors";
    }

    // ================= FURNITURE =================
    @GetMapping("/furniture")
    public String furniture(Model model, HttpSession session) {
        if (!isAdmin(session)) return "redirect:/login";

        List<Room> rooms = roomRepository.findAll();

        Map<Long, Map<String, Furniture>> furnitureMap = new HashMap<>();

        for (Room room : rooms) {
            List<Furniture> list = furnitureRepository.findByRoomRoomId(room.getRoomId());

            Map<String, Furniture> map = new HashMap<>();

            for (Furniture f : list) {
                // ✅ FIX: force keys to match HTML exactly
                String type = f.getFurnitureType().trim().toLowerCase();

                if (type.equals("bed")) {
                    map.put("Bed", f);
                } else if (type.equals("table")) {
                    map.put("Table", f);
                } else if (type.equals("chair")) {
                    map.put("Chair", f);
                }
            }

            furnitureMap.put(room.getRoomId(), map);
        }

        model.addAttribute("rooms", rooms);
        model.addAttribute("furnitureMap", furnitureMap);

        return "admin-furniture";
    }
    @PostMapping("/furniture/add")
    public String addFurniture(@RequestParam String furnitureType,
                               @RequestParam Long roomId,
                               @RequestParam int quantity) {

        Room room = roomRepository.findById(roomId).orElse(null);

        if (room != null) {

            String type = furnitureType.trim().toLowerCase();

            Furniture existing = furnitureRepository
                    .findByRoomRoomId(roomId)
                    .stream()
                    .filter(f -> f.getFurnitureType().trim().equalsIgnoreCase(type))
                    .findFirst()
                    .orElse(null);

            if (existing != null) {
                existing.setQuantity(existing.getQuantity() + quantity);
                furnitureRepository.save(existing);
            } else {
                Furniture furniture = new Furniture();
                furniture.setFurnitureType(type); // stored as lowercase
                furniture.setQuantity(quantity);
                furniture.setStatus("GOOD");
                furniture.setRoom(room);

                furnitureRepository.save(furniture);
            }
        }

        return "redirect:/admin/furniture";
    }
 // ================= COMPLAINTS =================
    
    @GetMapping("/complaints")
    public String viewComplaints(Model model, HttpSession session) {

    	if (!isAdmin(session)) return "redirect:/login";

        List<Complaint> complaints =
                complaintRepository.findAllByOrderByCreatedAtDesc();

        model.addAttribute("complaints", complaints);
        model.addAttribute("userName", session.getAttribute("userName"));

        return "admin-complaints";
    }
    
    @PostMapping("/complaints/resolve")
    public String resolveComplaint(@RequestParam Long id, HttpSession session) {

        if (!isAdmin(session)) return "redirect:/login";

        Complaint complaint = complaintRepository.findById(id).orElse(null);

        if (complaint != null) {
            complaint.setStatus("RESOLVED");
            complaintRepository.save(complaint);
        }

        return "redirect:/admin/complaints";
    }
    
    @PostMapping("/complaints/reply")
    public String replyComplaint(@RequestParam Long id,
                                 @RequestParam String reply,
                                 HttpSession session,
                                 RedirectAttributes redirectAttributes) {

        // 🔒 Check admin
        if (!isAdmin(session)) return "redirect:/login";

        Complaint complaint = complaintRepository.findById(id).orElse(null);

        if (complaint == null) {
            redirectAttributes.addFlashAttribute("errorMessage", "Complaint not found");
            return "redirect:/admin/complaints";
        }

        // 🚫 BLOCK if already RESOLVED
        if ("RESOLVED".equalsIgnoreCase(complaint.getStatus())) {
            redirectAttributes.addFlashAttribute("errorMessage",
                    "Cannot reply. Complaint is already resolved.");
            return "redirect:/admin/complaints";
        }

        // ✅ ALLOW reply only if not resolved
        complaint.setAdminReply(reply);
        complaint.setRepliedAt(LocalDateTime.now());
        complaint.setStatus("REPLIED");
        complaint.setRead(false);

        complaintRepository.save(complaint);

        redirectAttributes.addFlashAttribute("successMessage",
                "Reply sent successfully!");

        return "redirect:/admin/complaints";
    }
    
 // ================= DutyLeave =================
    @GetMapping("/dutyleave")
    public String viewLeaves(Model model) {

        List<DutyLeave> leaves = dutyLeaveRepository.findAll();

        // sort latest first
        leaves.sort((a, b) -> b.getCreatedAt().compareTo(a.getCreatedAt()));

        model.addAttribute("leaves", leaves); // ✅ only once

        return "admin-dutyleave";
    }
    
    @PostMapping("/dutyleave/approve")
    public String approve(@RequestParam Long id, RedirectAttributes redirectAttributes) {

        DutyLeave leave = dutyLeaveRepository.findById(id).orElse(null);

        if (leave != null) {

            if ("PENDING".equals(leave.getStatus())) {
                leave.setStatus("APPROVED");
                dutyLeaveRepository.save(leave);
            } else {
                redirectAttributes.addFlashAttribute("errorMessage",
                        "❌ Cannot approve. Already " + leave.getStatus());
            }
        }

        return "redirect:/admin/dutyleave";
    }

    @PostMapping("/dutyleave/reject")
    public String reject(@RequestParam Long id, RedirectAttributes redirectAttributes) {

        DutyLeave leave = dutyLeaveRepository.findById(id).orElse(null);

        if (leave != null) {

            if ("PENDING".equals(leave.getStatus())) {
                leave.setStatus("REJECTED");
                dutyLeaveRepository.save(leave);
            } else {
                redirectAttributes.addFlashAttribute("errorMessage",
                        "❌ Cannot reject. Already " + leave.getStatus());
            }
        }

        return "redirect:/admin/dutyleave";
    }
    
    
 // ================= Inbox =================
    
    
    @GetMapping("/inbox")
    public String adminInbox(Model model, HttpSession session) {

        if (!isAdmin(session)) return "redirect:/login";

        model.addAttribute("messages", inboxRepository.findAllByOrderByCreatedAtDesc());

        return "admin-inbox";
    }
    
    
    @PostMapping("/inbox/send")
    public String sendMessage(@RequestParam String message,
                              HttpSession session) {

        if (!isAdmin(session)) return "redirect:/login";

        InboxMessage msg = new InboxMessage();
        msg.setMessage(message);
        msg.setCreatedAt(LocalDateTime.now());
        msg.setSentBy("ADMIN");

        inboxRepository.save(msg);

        return "redirect:/admin/inbox";
    }

    // ================= HELPER =================
    private boolean isAdmin(HttpSession session) {
        return session.getAttribute("userType") != null &&
               "ADMIN".equals(session.getAttribute("userType"));
    }
    
    
    
    /*@GetMapping("/fix-counts")
    public String fixCounts() {
        List<Hostel> hostels = hostelRepository.findAll();

        for (Hostel h : hostels) {
            hostelService.updateCounts(h.getHostelId());
        }

        return "redirect:/admin/hostels";
    }*/
}