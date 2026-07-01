package Smart_HR.Employee.dto;

import Smart_HR.Employee.model.AnnouncementReply;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class AnnouncementReplyDto {
    private Long id;
    private String content;
    private LocalDateTime datePosted;
    private UserDto author;

    public static AnnouncementReplyDto from(AnnouncementReply r) {
        AnnouncementReplyDto dto = new AnnouncementReplyDto();
        dto.setId(r.getId());
        dto.setContent(r.getContent());
        dto.setDatePosted(r.getDatePosted());
        if (r.getAuthor() != null) {
            dto.setAuthor(UserDto.from(r.getAuthor()));
        }
        return dto;
    }
}
