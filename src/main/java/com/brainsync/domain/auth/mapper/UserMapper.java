package com.brainsync.domain.auth.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.brainsync.domain.auth.entity.User;



@Mapper
public interface UserMapper {
    int insertUser(User user);

    User login(@Param("email") String email, @Param("password") String password);
    
    User findById(@Param("id") Long id);
}