package Smart_HR.Employee.dto;

import Smart_HR.Employee.model.Announcement;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class AnnouncementDto {
    private Long id;
    private String title;
    private String content;
    private LocalDateTime datePosted;
    private LocalDateTime expiryDate;
    private UserDto author;
    private java.util.List<AnnouncementReplyDto> replies;

    public static AnnouncementDto from(Announcement a) {
        AnnouncementDto dto = new AnnouncementDto();
        dto.setId(a.getId());
        dto.setTitle(a.getTitle());
        dto.setContent(a.getContent());
        dto.setDatePosted(a.getDatePosted());
        dto.setExpiryDate(a.getExpiryDate());
        if (a.getAuthor() != null) {
            dto.setAuthor(UserDto.from(a.getAuthor()));
        }
        if (a.getReplies() != null) {
            dto.setReplies(a.getReplies().stream().map(AnnouncementReplyDto::from).collect(java.util.stream.Collectors.toList()));
        }
        return dto;
    }
}
