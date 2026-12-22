package com.fintrack.service;

import com.fintrack.dto.AuthDTO;
import com.fintrack.dto.ProfileDTO;
import com.fintrack.entity.Profile;
import com.fintrack.repository.ProfileRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ProfileService {

    private final ProfileRepository profileRepository;
    private final EmailService emailService;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    @Value("${app.backend.url}")
    private String backendUrl;

    @Transactional
    public ProfileDTO register(ProfileDTO profileDTO){

        Profile profile = toProfile(profileDTO);
        profile.setActivationToken(UUID.randomUUID().toString());
        profile = profileRepository.save(profile);

        String link = backendUrl+"/activate?token="+profile.getActivationToken();
        String subject = "Activate your money manager application";
        String body = "Click on the following link to activate your account "+ link;
        emailService.sendMail(profile.getEmail(),subject,body);
        return toProfileDTO(profile);
    }

    public Boolean activateProfile(String activationToken){
        return profileRepository.findByActivationToken(activationToken).map(profile -> {
            profile.setIsActive(true);
            profileRepository.save(profile);
            return true;
        }).orElse(false);
    }

    public Boolean isAccountActive(String email){
        return profileRepository.findByEmail(email).map(profile -> profile.getIsActive()).orElse(false);
    }

    public Profile getCurrentProfile(){
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        return profileRepository.findByEmail(authentication.getName()).orElseThrow(()-> new UsernameNotFoundException("User not found"));
    }

    public ProfileDTO getPublicProfile(String email){
        Profile profile = null;
        if (email == null){
            profile = getCurrentProfile();
        } else {
            profile = profileRepository.findByEmail(email).orElseThrow(()-> new UsernameNotFoundException("User not found"));
        }
        return toProfileDTO(profile);
    }

    public Map<String, Object> authenticateAndGenerateToken(AuthDTO authDTO) {
        try{
            authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(authDTO.getEmail(),authDTO.getPassword()));
            String token = jwtService.generateToken(authDTO.getEmail());
            return Map.of(
                    "token",token,
                    "user",getPublicProfile(authDTO.getEmail()));
        } catch (Exception e){
            throw new RuntimeException("Invalid email or password");
        }
    }

    private ProfileDTO toProfileDTO(Profile profile){
        return ProfileDTO.builder()
                .id(profile.getId())
                .fullName(profile.getFullName())
                .email(profile.getEmail())
                .profileImageUrl(profile.getProfileImageUrl())
                .createdAt(profile.getCreatedAt())
                .updatedAt(profile.getUpdatedAt())
                .build();
    }

    private Profile toProfile(ProfileDTO profileDTO){
        return Profile.builder()
                .id(profileDTO.getId())
                .fullName(profileDTO.getFullName())
                .email(profileDTO.getEmail())
                .password(passwordEncoder.encode(profileDTO.getPassword()))
                .profileImageUrl(profileDTO.getProfileImageUrl())
                .createdAt(profileDTO.getCreatedAt())
                .updatedAt(profileDTO.getUpdatedAt())
                .build();
    }
}
