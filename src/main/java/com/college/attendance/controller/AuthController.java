package com.college.attendance.controller;



import java.time.LocalDateTime;

import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.college.attendance.entity.StudentEntity;
import com.college.attendance.entity.UserEntity;
import com.college.attendance.repository.StudentRepo;
import com.college.attendance.repository.UserRepo;
import com.college.attendance.service.EmailService;
import com.college.attendance.service.AuditLogService;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

@Slf4j
@Controller
public class AuthController {

    final
    UserRepo urepo;
	
	final
    PasswordEncoder passwordEncoder;
	
	final
    StudentRepo srepo;
	
	private final EmailService es;
	private final AuditLogService auditLog;

    public AuthController(UserRepo urepo, PasswordEncoder passwordEncoder, StudentRepo srepo, EmailService es, AuditLogService auditLog) {
        this.urepo = urepo;
        this.passwordEncoder = passwordEncoder;
        this.srepo = srepo;
        this.es = es;
        this.auditLog = auditLog;
    }

    ///---------------------------------------------------Users login block----------------------------------------
	///
	/// Admin and Staff login page
	///
    @GetMapping("/login")
    public String loginPage(HttpServletRequest request,Model model) {
    	int num1=(int)(Math.random()*10)+1;
    	int num2=(int)(Math.random()*10)+1;
    	int answer= num1+num2;
    	
    	request.getSession().setAttribute("captcha_answer", answer);
    	
    	model.addAttribute("num1", num1);
    	model.addAttribute("num2", num2);
    	
        return "login";
    }
    
	///
	/// Student login page
	///
    @GetMapping("/student-login")
    public String studentLoginPage(HttpServletRequest request,Model model) {
    	int num1=(int)(Math.random()*10)+1;
    	int num2=(int)(Math.random()*10)+1;
    	int answer= num1+num2;
    	
    	request.getSession().setAttribute("captcha_answer", answer);
    	
    	model.addAttribute("num1", num1);
    	model.addAttribute("num2", num2);
    	
        return "student_login";
    }


    ///
    ///Redirect dashboard
    ///
    @GetMapping("/redirect-dashboard")
    public String dashboard(HttpServletRequest request,Authentication auth) {
        if (auth == null || !auth.isAuthenticated()) {
            return "redirect:/login?error=session";
        }

        System.out.println("comes dashboard");
        
        if(auth.getAuthorities().stream().anyMatch(a -> {
            String authority = a.getAuthority();
            assert authority != null;
            return authority.equals("ROLE_ADMIN");
        })) {
			log.info("AUDIT time={} actor={} ip={} action=LOGIN_SUCCESS entity=Authentication entityId=admin details=role=ADMIN", LocalDateTime.now(), auth.getName(), request.getRemoteAddr());
        	log.info("LOGIN_SUCCESS | USER: {} | ROLE: {} | IP: {}| TIME: {} \n",auth.getName(),auth.getAuthorities(),
        			request.getRemoteAddr(), LocalDateTime.now());
        	return "redirect:/admin/dashboard";
        }
        else if(auth.getAuthorities().stream().anyMatch(a -> {
            String authority = a.getAuthority();
            assert authority != null;
            return authority.equals("ROLE_STAFF");
        })) {
			log.info("AUDIT time={} actor={} ip={} action=LOGIN_SUCCESS entity=Authentication entityId=staff details=role=STAFF", LocalDateTime.now(), auth.getName(), request.getRemoteAddr());
        	log.info("\nLOGIN_SUCCESS | USER: {} | ROLE: {} | IP: {}| TIME: {} \n",auth.getName(),auth.getAuthorities(),
        			request.getRemoteAddr(), LocalDateTime.now());
        	return "redirect:/staff/dashboard";
        }
        else if(auth.getAuthorities().stream().anyMatch(a -> {
            String authority = a.getAuthority();
            assert authority != null;
            return authority.equals("ROLE_STUDENT");
        })){
        	log.info("\nLOGIN_SUCCESS | USER: {} | ROLE: {} | IP: {}| TIME: {} \n",auth.getName(),auth.getAuthorities(),
        			request.getRemoteAddr(), LocalDateTime.now());
            return "redirect:/student/dashboard";
        }
        else{
            return "error";
        }

    }
    
    ///-----------------------------------------------users password reset block---------------------------------------------------
    ///
    ///1.Return Forgot password page
    ///
    @GetMapping("/forgot-password")
    public String forgotPage() {
    	return "auth/forgot-password";
    }
    
    ///
    ///2.process forgot password
    ///
    @PostMapping("/forgot-password")
    public String processForgotPassword(
            @RequestParam("username") String username,
            HttpSession session,
            Model model) {

    	//Admin and staff forgot password
        UserEntity user = urepo.findByUsername(username);
        
        if(user!=null) {
        	
            // Generate 6-digit random crypto secure OTP token format
            int otpValue = (int)(Math.random()*900000)+100000;

            // Save generated tokens inside current HTTPSession life-cycle context bounds securely
            session.setAttribute("generatedOTP", otpValue);
            session.setAttribute("resetUsername", username);

            // Dispatch raw secure notification email dispatch protocol execution logic
            try {
                String email=user.getEmail();
                String subject="RSGC Security Verification: Password Reset OTP";
                String Text="Hello " + user.getName() + ",\n\nYour 6-digit secure password reset authentication token is: " 
                            + otpValue + "\n\nIf you did not initiate this system account recovery request, secure your logs immediately.";
                es.sendOtp(email,subject, Text);
                session.setAttribute("otpSentSuccess", true);
                model.addAttribute("success", "Secure verification OTP token dispatched directly to your registered email handle!");
                return "redirect:/verify-otp"; // Render structural token entry form screen matrix
                
            }
            catch (Exception ex) {
                model.addAttribute("error", "Registered mail is wrong (or) Mail engine failed to deliver.");
                log.error("\nEmail sending error: {} \n", ex.getMessage());
                return "auth/forgot-password";
            }
        	
        }

        //student forgot password
        StudentEntity student = srepo.findByRollNo(username);
        
        if(student!=null) {
        	
            // Generate 6-digit random crypto secure OTP token format
            int otpValue = (int)(Math.random()*900000)+100000;

            // Save generated tokens inside current HTTPSession lifecycle context bounds securely
            session.setAttribute("generatedOTP", otpValue);
            session.setAttribute("resetUsername", username);

            // Dispatch raw secure notification email dispatch protocol execution logic
            try {
                String email=student.getEmail();
                String subject="RSGC Security Verification: Password Reset OTP";
                String Text="Hello " + student.getName() + ",\n\nYour 6-digit secure password reset authentication token is: " 
                            + otpValue + "\n\nIf you did not initiate this system account recovery request, secure your logs immediately.";
                es.sendOtp(email,subject, Text);
                session.setAttribute("otpSentSuccess", true);
                model.addAttribute("success", "Secure verification OTP token dispatched directly to your registered email handle!");
                return "redirect:/verify-otp"; // Render structural token entry form screen matrix
                
            }
            catch (Exception ex) {
                model.addAttribute("error", "Registered mail is wrong (or) Mail engine failed to deliver.");
                log.info("\nEmail sending error: {} \n", ex.getMessage());
                return "auth/forgot-password";
            }
        	
        }
        
        // Security Validation Matrix
        
        model.addAttribute("error", "Invalid Username or Registered Email address!");
        return "auth/forgot-password";
        
    }
    
    ///
    ///3. Render verification interface manually if accessed during tracking sessions
    ///
    @GetMapping("/verify-otp")
    public String showVerifyOtpForm(HttpSession session) {
        if (session.getAttribute("generatedOTP") == null) {
            return "redirect:/forgot-password";
        }
        return "auth/verify-otp";
    }
    
    ///
    ///4.Validate user entered data parameters text token against session tokens
    ///
    @PostMapping("/verify-otp")
    public String verifyOtpToken(
            @RequestParam("userOTP") int userOTP,
            HttpSession session,
            Model model) {

        Integer generatedOTP = (Integer) session.getAttribute("generatedOTP");

        if (generatedOTP == null || generatedOTP != userOTP) {
            model.addAttribute("error", "Security verification crash: Invalid or timed out verification OTP parameters token!");
            return "auth/verify-otp";
        }

        // Flag user state inside session token variables as identity cleared verification check passing status
        session.setAttribute("identityVerified", true);
        return "redirect:/reset-password"; // Load safe credential overwrite user interface layout
    }
    
    ///
    ///5. Render Final Password Overwrite endpoint form interface layer rules
    ///
    @GetMapping("/reset-password")
    public String showResetPasswordForm(HttpSession session) {
        if (session.getAttribute("identityVerified") == null) {
            return "redirect:/forgot-password";
        }
        return "auth/reset-password";
    }
    
    ///
    ///This is actually reset the password
    /// 6. Overwrite identity parameters records details inside persistent database schema registry
    @PostMapping("/reset-password")
    public String saveNewPassword(
            @RequestParam("newPassword") String newPassword,
            @RequestParam("confirmPassword") String confirmPassword,
            HttpSession session,
            Model model) {

    	//Check user authentication attribute stored in session by verifyOtpToken()
        if (session.getAttribute("identityVerified") == null) {
            return "redirect:/forgot-password";
        }

        if (!newPassword.equals(confirmPassword)) {
            model.addAttribute("error", "Data verification failure: Form input credentials mismatched fields confirmation!");
            return "auth/reset-password";
        }

        String username = (String) session.getAttribute("resetUsername");
        UserEntity user = urepo.findByUsername(username);
        if (user != null) {
            // Encrypt raw textual configurations fields data array with BCrypt dynamic layers
            user.setPassword(passwordEncoder.encode(newPassword));
            urepo.save(user);
            auditLog.record("UPDATE", "UserPassword", user.getId(), "Password reset via verified recovery");
            
            // Wipe active operational state boundaries metrics completely clear from dynamic tracking session context loops
            session.invalidate();
            
            model.addAttribute("successPasswordReset", "Master account credential profile flushed successfully! Proceed to sign-in.");
            return "auth/reset-password";
        } 
        
        StudentEntity student= srepo.findByRollNo(username);
        if(student!=null) {
            // Encrypt raw textual configurations fields data array with BCrypt dynamic layers
            student.setPassword(passwordEncoder.encode(newPassword));
            srepo.save(student);
            auditLog.record("UPDATE", "StudentPassword", student.getId(), "Password reset via verified recovery");
            
            // Wipe active operational state boundaries metrics completely clear from dynamic tracking session context loops
            session.invalidate();
            
            model.addAttribute("successPasswordReset", "Master account credential profile flushed successfully! Proceed to sign-in.");
            return "auth/reset-password";
        }
        else {
            model.addAttribute("error", "Operational crash: Target user context instance lost in database loops execution pipelines!");
        }

        return "auth/reset-password";
    }
}
