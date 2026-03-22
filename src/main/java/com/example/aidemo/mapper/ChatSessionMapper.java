package com.example.aidemo.mapper;

import com.example.aidemo.entity.ChatSession;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.Date;

/**
* @author yangbaolin
* @description 针对表【chat_session】的数据库操作Mapper
* @createDate 2026-03-20 15:40:28
* @Entity com.example.aidemo.domain.ChatSession
*/
@Mapper
public interface ChatSessionMapper {

    int deleteByPrimaryKey(Long id);

    int insert(ChatSession record);

    int insertSelective(ChatSession record);

    ChatSession selectByPrimaryKey(Long id);

    /** 按业务 session_id（UUID/客户端会话键）查询 */
    ChatSession selectBySessionId(@Param("sessionId") String sessionId);

    int updateByPrimaryKeySelective(ChatSession record);

    int updateByPrimaryKey(ChatSession record);

    int updateLastActiveBySessionId(@Param("sessionId") String sessionId, @Param("lastActiveTime") Date lastActiveTime);

}
