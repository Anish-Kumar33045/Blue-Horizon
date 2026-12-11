package com.anish.apartment_management_system.service;

import com.anish.apartment_management_system.dto.Dtos.*;
import com.anish.apartment_management_system.entity.Notice;
import com.anish.apartment_management_system.entity.enums.NoticeVisibility;
import com.anish.apartment_management_system.entity.enums.Role;
import com.anish.apartment_management_system.entity.User;
import com.anish.apartment_management_system.exception.ResourceNotFoundException;
import com.anish.apartment_management_system.repository.NoticeRepository;
import com.anish.apartment_management_system.repository.UserRepository;
import com.anish.apartment_management_system.security.UserPrincipal;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class NoticeService {

    private final NoticeRepository noticeRepository;
    private final UserRepository userRepository;

    public NoticeService(NoticeRepository noticeRepository, UserRepository userRepository) {
        this.noticeRepository = noticeRepository;
        this.userRepository = userRepository;
    }

    public List<NoticeResponse> listAll() {
        return noticeRepository.findAllByOrderByCreatedAtDesc().stream()
                .map(NoticeResponse::from)
                .toList();
    }

    public List<NoticeResponse> listForRole(Role role) {
        List<NoticeVisibility> visibilities = switch (role) {
            case RESIDENT -> List.of(NoticeVisibility.RESIDENT, NoticeVisibility.BOTH);
            case STAFF -> List.of(NoticeVisibility.STAFF, NoticeVisibility.BOTH);
            case ADMIN -> List.of(NoticeVisibility.RESIDENT, NoticeVisibility.STAFF, NoticeVisibility.BOTH);
        };
        return noticeRepository.findByVisibilityInOrderByCreatedAtDesc(visibilities).stream()
                .map(NoticeResponse::fromAudience)
                .toList();
    }

    @Transactional
    public NoticeResponse create(UserPrincipal principal, NoticeRequest request) {
        User creator = userRepository.findById(principal.getId())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        Notice notice = new Notice();
        notice.setTitle(request.getTitle());
        notice.setContent(request.getContent());
        notice.setVisibility(request.getVisibility());
        notice.setCreatedBy(creator);
        return NoticeResponse.from(noticeRepository.save(notice));
    }

    @Transactional
    public NoticeResponse update(Long id, NoticeRequest request) {
        Notice notice = find(id);
        notice.setTitle(request.getTitle());
        notice.setContent(request.getContent());
        notice.setVisibility(request.getVisibility());
        return NoticeResponse.from(noticeRepository.save(notice));
    }

    @Transactional
    public void delete(Long id) {
        noticeRepository.delete(find(id));
    }

    private Notice find(Long id) {
        return noticeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Notice not found"));
    }
}
