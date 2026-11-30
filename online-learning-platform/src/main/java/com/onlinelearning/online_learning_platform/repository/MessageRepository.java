
package com.onlinelearning.online_learning_platform.repository;

import com.onlinelearning.online_learning_platform.model.Message;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

// Handles database operations for messages.
@Repository
public interface MessageRepository extends JpaRepository<Message, Long> {

    // Finds messages sent by a particular user, newest first.
    List<Message> findBySenderEmailOrderBySentAtDesc(String senderEmail);

    // Finds messages received by a particular user, newest first.
    List<Message> findByRecipientEmailOrderBySentAtDesc(String recipientEmail);
}
