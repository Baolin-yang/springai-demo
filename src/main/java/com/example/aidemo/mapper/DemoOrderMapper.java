package com.example.aidemo.mapper;

import com.example.aidemo.domain.DemoOrder;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
* @author yangbaolin
* @description 针对表【demo_order(客服演示-订单)】的数据库操作Mapper
* @createDate 2026-03-22 12:42:52
* @Entity com.example.aidemo.domain.DemoOrder
*/
@Mapper
public interface DemoOrderMapper {

    int deleteByPrimaryKey(Long id);

    int insert(DemoOrder record);

    int insertSelective(DemoOrder record);

    DemoOrder selectByPrimaryKey(Long id);

    DemoOrder selectByOrderNo(@Param("orderNo") String orderNo);

    int updateByPrimaryKeySelective(DemoOrder record);

    int updateByPrimaryKey(DemoOrder record);

}
