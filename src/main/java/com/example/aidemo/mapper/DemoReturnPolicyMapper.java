package com.example.aidemo.mapper;

import com.example.aidemo.domain.DemoReturnPolicy;

/**
* @author yangbaolin
* @description 针对表【demo_return_policy(客服演示-退换货政策)】的数据库操作Mapper
* @createDate 2026-03-22 12:42:52
* @Entity com.example.aidemo.domain.DemoReturnPolicy
*/
public interface DemoReturnPolicyMapper {

    int deleteByPrimaryKey(Long id);

    int insert(DemoReturnPolicy record);

    int insertSelective(DemoReturnPolicy record);

    DemoReturnPolicy selectByPrimaryKey(Long id);

    int updateByPrimaryKeySelective(DemoReturnPolicy record);

    int updateByPrimaryKey(DemoReturnPolicy record);

}
