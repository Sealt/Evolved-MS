package com.benin.evolved.user.service;

import com.benin.evolved.user.model.entity.VerifyCode;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * <p>
 *  服务类
 * </p>
 *
 * @author benin
 * @since 2024-03-20
 */
public interface IVerifyCodeService extends IService<VerifyCode> {
    boolean createVerifyCode(String mobile,String scene);
    boolean checkVerifyCode(String mobile,String code);
}
