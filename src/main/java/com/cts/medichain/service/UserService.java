package com.cts.medichain.service;

import com.cts.medichain.repository.UserRepository;
import com.cts.medichain.entity.User;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class UserService {

    @Autowired
    private UserRepository userRepository;

    private BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    public User register(User user) {

    		//Check duplicate username
    	    if (userRepository.existsByUsername(user.getUsername())) {
    	        throw new RuntimeException("Username already exists");
    	    }

    	    //Check duplicate email
    	    if (userRepository.existsByEmail(user.getEmail())) {
    	        throw new RuntimeException("Email already exists");
    	    }

    	    //Check duplicate phone
    	    if (userRepository.existsByPhone(user.getPhone())) {
    	        throw new RuntimeException("Phone already exists");
    	    }

    	    //Encode password
    	    user.setPassword(passwordEncoder.encode(user.getPassword()));

    	    user.setActive(true);
    	    return userRepository.save(user);

    }
    
    

    public Optional<User> login(String username, String password) {
        Optional<User> userOpt = userRepository.findByUsername(username);
        if (userOpt.isPresent() && passwordEncoder.matches(password, userOpt.get().getPassword())) {
            return userOpt;
        }
        return Optional.empty();
    }

    public Optional<String> forgotUsername(String email) {
        return userRepository.findByEmail(email).map(User::getUsername);
    }

    public boolean resetPassword(String email, String newPassword) {
        Optional<User> userOpt = userRepository.findByEmail(email);
        if (userOpt.isPresent()) {
            User user = userOpt.get();
            user.setPassword(passwordEncoder.encode(newPassword));
            userRepository.save(user);
            return true;
        }
        return false;
    }
    
    

 // ✅ ADD THIS METHOD
     public List<User> getAllUsers() {
         return userRepository.findAll();
     }

}
