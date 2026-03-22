package com.example.aidemo.mapper;

import com.example.aidemo.entity.ChatMessage;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
* @author yangbaolin
* @description 针对表【chat_message】的数据库操作Mapper
* @createDate 2026-03-20 15:40:28
* @Entity com.example.aidemo.domain.ChatMessage
*/
@Mapper
public interface ChatMessageMapper {

    int deleteByPrimaryKey(Long id);

    int insert(ChatMessage record);

    int insertSelective(ChatMessage record);

    ChatMessage selectByPrimaryKey(Long id);

    List<ChatMessage> selectBySessionIdOrderByIdAsc(@Param("sessionId") String sessionId);

    int deleteBySessionId(@Param("sessionId") String sessionId);

    int updateByPrimaryKeySelective(ChatMessage record);

    int updateByPrimaryKey(ChatMessage record);

}
