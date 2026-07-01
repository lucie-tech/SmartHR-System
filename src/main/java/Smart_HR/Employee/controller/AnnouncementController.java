package Smart_HR.Employee.controller;

import Smart_HR.Employee.dto.AnnouncementDto;
import Smart_HR.Employee.dto.MessageResponse;
import Smart_HR.Employee.model.Announcement;
import Smart_HR.Employee.model.User;
import Smart_HR.Employee.repository.AnnouncementRepository;
import Smart_HR.Employee.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/announcements")
@CrossOrigin(origins = "*", maxAge = 3600)
public class AnnouncementController {

    @Autowired
    private AnnouncementRepository announcementRepository;

    @Autowired
    private UserRepository userRepository;

    @GetMapping({"", "/"})
    @Transactional(readOnly = true)
    public ResponseEntity<Page<AnnouncementDto>> getAnnouncements(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "6") int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("datePosted").descending());
        Page<Announcement> result = announcementRepository.findAll(pageable);
        return ResponseEntity.ok(result.map(AnnouncementDto::from));
    }

    @PostMapping({"", "/"})
    @PreAuthorize("hasRole('ADMIN') or hasRole('HR_MANAGER') or hasRole('DEPARTMENT_MANAGER')")
    @Transactional
    public ResponseEntity<AnnouncementDto> createAnnouncement(@RequestBody Announcement announcement, Authentication authentication) {
        User author = userRepository.findByEmail(authentication.getName()).orElseThrow();
        announcement.setAuthor(author);
        announcement.setDatePosted(LocalDateTime.now());
        Announcement saved = announcementRepository.save(announcement);
        return ResponseEntity.ok(AnnouncementDto.from(saved));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('HR_MANAGER')")
    public ResponseEntity<?> deleteAnnouncement(@PathVariable Long id) {
        announcementRepository.deleteById(id);
        return ResponseEntity.ok(new MessageResponse("Announcement deleted successfully"));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('HR_MANAGER') or hasRole('DEPARTMENT_MANAGER')")
    @Transactional
    public ResponseEntity<AnnouncementDto> updateAnnouncement(@PathVariable Long id,
            @RequestBody Announcement updatedAnnouncement) {
        Announcement announcement = announcementRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Announcement not found"));
        announcement.setTitle(updatedAnnouncement.getTitle());
        announcement.setContent(updatedAnnouncement.getContent());
        Announcement saved = announcementRepository.save(announcement);
        return ResponseEntity.ok(AnnouncementDto.from(saved));
    }

    @PostMapping("/{id}/replies")
    @PreAuthorize("isAuthenticated()") 
    @Transactional
    public ResponseEntity<AnnouncementDto> addReply(@PathVariable Long id,
            @RequestBody java.util.Map<String, String> payload, Authentication authentication) {
        Announcement announcement = announcementRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Announcement not found"));
        
        User author = userRepository.findByEmail(authentication.getName()).orElseThrow();
        
        Smart_HR.Employee.model.AnnouncementReply reply = Smart_HR.Employee.model.AnnouncementReply.builder()
                .content(payload.get("content"))
                .author(author)
                .announcement(announcement)
                .datePosted(LocalDateTime.now())
                .build();
                
        if (announcement.getReplies() == null) {
            announcement.setReplies(new java.util.ArrayList<>());
        }
        announcement.getReplies().add(reply);
        
        Announcement saved = announcementRepository.save(announcement);
        return ResponseEntity.ok(AnnouncementDto.from(saved));
    }
}

