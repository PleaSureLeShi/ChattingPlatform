package com.selina.chatplatform.dto;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class UpdateTagsRequest {
    private List<String> tags; // 新标签数组
}