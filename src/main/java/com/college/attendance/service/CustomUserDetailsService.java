package com.college.attendance.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import com.college.attendance.entity.StudentEntity;
import com.college.attendance.entity.UserEntity;
import com.college.attendance.repository.StudentRepo;
import com.college.attendance.repository.UserRepo;

@Service
public class CustomUserDetailsService implements UserDetailsService {

    @Autowired
    private UserRepo userRepository;
    
    @Autowired
    private StudentRepo srepo;

    @Override
    public UserDetails loadUserByUsername(String username)
            throws UsernameNotFoundException {

        UserEntity user = userRepository.findByUsername(username);
        
        if(user != null) {
        	return org.springframework.security.core.userdetails.User
                    .withUsername(user.getUsername())
                    .password(user.getPassword())
                    .authorities("ROLE_"+user.getRole().name())
                    .build();
        }
        throw new UsernameNotFoundException("User not found");
    }

    public UserDetails loadStudentByRollNo(String rollNo) throws UsernameNotFoundException {
        StudentEntity student = srepo.findByRollNo(rollNo);
        if (student == null) throw new UsernameNotFoundException("Student not found");
        return org.springframework.security.core.userdetails.User
                .withUsername(student.getRollNo())
                .password(student.getPassword())
                .authorities("ROLE_STUDENT")
                .build();
    }
}
