package com.example.aidemo.mapper;

import com.example.aidemo.domain.DemoProduct;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
* @author yangbaolin
* @description 针对表【demo_product(客服演示-商品)】的数据库操作Mapper
* @createDate 2026-03-22 12:42:52
* @Entity com.example.aidemo.domain.DemoProduct
*/
@Mapper
public interface DemoProductMapper {

    int deleteByPrimaryKey(Long id);

    int insert(DemoProduct record);

    int insertSelective(DemoProduct record);

    DemoProduct selectByPrimaryKey(Long id);

    DemoProduct selectByProductName(@Param("productName") String productName);

    int updateByPrimaryKeySelective(DemoProduct record);

    int updateByPrimaryKey(DemoProduct record);

}
