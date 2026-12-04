package com.abatye.family_help_uae.service;

import com.abatye.family_help_uae.model.Message;

import java.util.List;
import java.util.Optional;

public interface MessageService {

    Message save(Message message);

    Optional<Message> findById(Long id);

    List<Message> findAll();

    List<Message> findByHelpTaskId(Long helpTaskId);

    List<Message> findByHelpTaskIdOrderByCreatedAtAsc(Long helpTaskId);

    List<Message> findBySenderFamilyId(Long senderFamilyId);

    List<Message> findByReceiverFamilyId(Long receiverFamilyId);
    
    List<Message> findByConversation(Long familyA, Long familyB);

    List<Message> getRecentConversations(Long familyId);

    long getUnreadCount(Long familyId);

    void markAsRead(Long receiverId, Long senderId);

    void deleteById(Long id);
}
