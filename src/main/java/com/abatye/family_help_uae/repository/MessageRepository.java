package com.abatye.family_help_uae.repository;

import com.abatye.family_help_uae.model.Message;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MessageRepository extends JpaRepository<Message, Long> {

    List<Message> findByHelpTaskId(Long helpTaskId);

    List<Message> findByReceiverFamilyId(Long receiverFamilyId);

    List<Message> findByReceiverFamilyIdAndSenderFamilyIdAndIsReadFalse(Long receiverId, Long senderId);

    long countByReceiverFamilyIdAndIsReadFalse(Long receiverFamilyId);

    List<Message> findBySenderFamilyId(Long senderFamilyId);

    List<Message> findBySenderFamilyIdOrReceiverFamilyId(Long senderId, Long receiverId);

    @org.springframework.data.jpa.repository.Query("SELECT m FROM Message m WHERE (m.senderFamily.id = :f1 AND m.receiverFamily.id = :f2) OR (m.senderFamily.id = :f2 AND m.receiverFamily.id = :f1) ORDER BY m.createdAt ASC")
    List<Message> findConversation(@org.springframework.data.repository.query.Param("f1") Long familyA, @org.springframework.data.repository.query.Param("f2") Long familyB);

    List<Message> findByHelpTaskIdOrderByCreatedAtAsc(Long helpTaskId);

    @org.springframework.data.jpa.repository.Query(value = 
        "SELECT * FROM message m WHERE m.id IN (" +
        "  SELECT MAX(id) FROM message " +
        "  WHERE sender_family_id = :familyId OR receiver_family_id = :familyId " +
        "  GROUP BY LEAST(sender_family_id, receiver_family_id), GREATEST(sender_family_id, receiver_family_id)" +
        ") ORDER BY m.created_at DESC", nativeQuery = true)
    List<Message> findRecentConversations(@org.springframework.data.repository.query.Param("familyId") Long familyId);

    void deleteBySenderFamilyIdOrReceiverFamilyId(Long senderId, Long receiverId);
}
