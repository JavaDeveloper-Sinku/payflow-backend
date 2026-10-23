
package com.payflow.auth.service;

import com.payflow.auth.dto.CreateTeamMemberRequest;
import com.payflow.auth.dto.TeamMemberResponse;
import com.payflow.auth.dto.UpdateTeamMemberRequest;
import com.payflow.auth.entity.User;
import com.payflow.auth.repository.UserRepository;
import com.payflow.company.entity.Company;
import com.payflow.company.repository.CompanyRepository;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class TeamMemberService {

    private final UserRepository userRepository;
    private final CompanyRepository companyRepository;
    private final PasswordEncoder passwordEncoder;
    private final CurrentUserService currentUserService;

    @Transactional
    public TeamMemberResponse createTeamMember(CreateTeamMemberRequest request) {
        User currentUser = requireTeamManagementPermission();

        if (userRepository.existsByEmail(request.getEmail())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "Email already registered"
            );
        }

        validateAssignableRole(currentUser, request.getRole().name());

        Long companyId = currentUserService.getCurrentCompanyId();

        Company company = companyRepository.findById(companyId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Company not found"
                ));

        String temporaryPassword =
                UUID.randomUUID().toString().substring(0, 12);

        User user = User.builder()
                .name(request.getName())
                .email(request.getEmail())
                .password(passwordEncoder.encode(temporaryPassword))
                .role(request.getRole())
                .company(company)
                .enabled(true)
                .build();

        User savedUser = userRepository.save(user);


        // Add a secure invitation/reset-password flow before production use.
        TeamMemberResponse response = toResponse(savedUser);

        return TeamMemberResponse.builder()
                .userId(response.getUserId())
                .name(response.getName())
                .email(response.getEmail())
                .role(response.getRole())
                .companyName(response.getCompanyName())
                .enabled(response.isEnabled())
                .temporaryPassword(temporaryPassword)
                .build();
    }

    @Transactional(readOnly = true)
    public List<TeamMemberResponse> getTeamMembers() {
        requireTeamManagementPermission();

        Long companyId = currentUserService.getCurrentCompanyId();

        return userRepository.findByCompany_Id(companyId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public TeamMemberResponse updateStatus(
            Long userId,
            boolean enabled
    ) {
        User currentUser = requireTeamManagementPermission();
        User user = findTeamMemberForCurrentCompany(userId);

        if (user.getId().equals(currentUser.getId())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "You cannot change your own account status"
            );
        }

        user.setEnabled(enabled);

        return toResponse(userRepository.save(user));
    }

    @Transactional
    public TeamMemberResponse updateTeamMember(
            Long userId,
            UpdateTeamMemberRequest request
    ) {
        User currentUser = requireTeamManagementPermission();
        User user = findTeamMemberForCurrentCompany(userId);

        if (user.getId().equals(currentUser.getId())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "You cannot update your own team role here"
            );
        }

        if (!user.getEmail().equals(request.getEmail())
                && userRepository.existsByEmail(request.getEmail())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "Email already registered"
            );
        }

        validateAssignableRole(currentUser, request.getRole().name());

        user.setName(request.getName());
        user.setEmail(request.getEmail());
        user.setRole(request.getRole());

        return toResponse(userRepository.save(user));
    }

    @Transactional
    public void deleteTeamMember(Long userId) {
        User currentUser = requireTeamManagementPermission();
        User user = findTeamMemberForCurrentCompany(userId);

        if (user.getId().equals(currentUser.getId())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "You cannot delete your own account"
            );
        }

        userRepository.delete(user);
    }

    private User requireTeamManagementPermission() {
        User currentUser = currentUserService.getCurrentUser();
        String role = currentUser.getRole().name();

        if (!role.equals("OWNER") && !role.equals("ADMIN")) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "You do not have permission to manage team members"
            );
        }

        return currentUser;
    }

    private void validateAssignableRole(
            User currentUser,
            String requestedRole
    ) {
        if (requestedRole.equals("OWNER")) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "OWNER role cannot be assigned through team management"
            );
        }

        if (requestedRole.equals("ADMIN")
                && !currentUser.getRole().name().equals("OWNER")) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Only the company owner can assign the ADMIN role"
            );
        }
    }

    private User findTeamMemberForCurrentCompany(Long userId) {
        Long companyId = currentUserService.getCurrentCompanyId();

        return userRepository.findByIdAndCompany_Id(userId, companyId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Team member not found"
                ));
    }

    private TeamMemberResponse toResponse(User user) {
        return TeamMemberResponse.builder()
                .userId(user.getId())
                .name(user.getName())
                .email(user.getEmail())
                .role(user.getRole().name())
                .companyName(user.getCompany().getName())
                .enabled(user.isEnabled())
                .build();
    }
}
