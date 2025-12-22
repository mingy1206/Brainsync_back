package com.brainsync.domain.auth.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.brainsync.domain.auth.entity.User;



@Mapper
public interface UserMapper {
    int insertUser(User user);

    User login(@Param("email") String email);

    User findById(@Param("id") Long id);
    
    int updateUser(User user);
}