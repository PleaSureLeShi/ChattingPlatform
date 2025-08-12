package com.selina.chatplatform.controller;

import com.selina.chatplatform.entity.FriendMessage;
import com.selina.chatplatform.repository.FriendMessageRepository;
import com.selina.chatplatform.service.FriendMessageService;
import lombok.Getter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class FriendMessageController {

    @Getter
    private final FriendMessageRepository messageRepository;
    private final FriendMessageService messageService;

    @Autowired
    public FriendMessageController(FriendMessageRepository messageRepository, FriendMessageService messageService) {
        this.messageRepository = messageRepository;
        this.messageService = messageService;
    }


    @GetMapping("/getMessages")
    public Page<FriendMessage> getMessages(
            @RequestParam("user1") Long user1,
            @RequestParam("user2") Long user2,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {

        return messageService.getChatHistory(user1, user2, page, size);
    }

}
