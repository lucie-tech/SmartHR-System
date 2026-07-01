package Smart_HR.Employee.repository;

import Smart_HR.Employee.model.AnnouncementReply;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface AnnouncementReplyRepository extends JpaRepository<AnnouncementReply, Long> {
}
