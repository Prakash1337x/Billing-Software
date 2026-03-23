package com.sivam.crackers.controller;

import com.sivam.crackers.model.BusinessProfile;
import com.sivam.crackers.repository.BusinessProfileRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/admin")
@CrossOrigin(origins = "*")
public class BusinessProfileController {

    @Autowired
    private BusinessProfileRepository profileRepository;

    @GetMapping("/profile")
    public ResponseEntity<BusinessProfile> getProfile() {
        List<BusinessProfile> profiles = profileRepository.findAll();
        if (profiles.isEmpty()) {
            BusinessProfile def = new BusinessProfile();
            return ResponseEntity.ok(profileRepository.save(def));
        }
        return ResponseEntity.ok(profiles.get(0));
    }

    @PutMapping("/profile")
    public ResponseEntity<BusinessProfile> updateProfile(@RequestBody BusinessProfile profile) {
        List<BusinessProfile> existing = profileRepository.findAll();
        if (!existing.isEmpty()) {
            profile.setId(existing.get(0).getId());
        }
        return ResponseEntity.ok(profileRepository.save(profile));
    }
}
