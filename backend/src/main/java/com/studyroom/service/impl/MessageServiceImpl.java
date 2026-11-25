package com.studyroom.service.impl;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.studyroom.common.PageResult;
import com.studyroom.entity.Message;
import com.studyroom.mapper.MessageMapper;
import com.studyroom.service.MessageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 留言服务实现类
 * 实现留言相关的业务逻辑
 */
@Service
public class MessageServiceImpl implements MessageService {

    @Autowired
    private MessageMapper messageMapper;

    /**
     * 分页查询留言列表
     */
    @Override
    public PageResult<Message> findList(Integer pageNum, Integer pageSize, Integer userId, String title, Integer status) {
        PageHelper.startPage(pageNum, pageSize);
        List<Message> list = messageMapper.findList(userId, title, status);
        PageInfo<Message> pageInfo = new PageInfo<>(list);
        return new PageResult<>(pageInfo.getTotal(), pageInfo.getList(), pageNum, pageSize);
    }

    /**
     * 根据ID查询留言
     */
    @Override
    public Message findById(Integer id) {
        return messageMapper.findById(id);
    }

    /**
     * 新增留言
     */
    @Override
    public String add(Message message) {
        messageMapper.insert(message);
        return null;
    }

    /**
     * 回复留言
     * 更新回复内容、回复人和回复时间，状态改为已回复
     */
    @Override
    public String reply(Integer id, String reply, Integer replyUserId) {
        Message message = messageMapper.findById(id);
        if (message == null) {
            return "留言不存在";
        }
        message.setReply(reply);
        message.setReplyUserId(replyUserId);
        message.setReplyTime(LocalDateTime.now());
        message.setStatus(1);
        messageMapper.update(message);
        return null;
    }

    /**
     * 删除留言
     */
    @Override
    public String delete(Integer id) {
        messageMapper.deleteById(id);
        return null;
    }
}
