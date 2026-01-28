package com.benin.evolved.user.service.impl;

import cn.hutool.core.util.RandomUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.benin.evolved.common.exception.BusinessException;
import com.benin.evolved.common.model.ErrorCode;
import com.benin.evolved.common.utils.JwtUtils;
import com.benin.evolved.user.model.entity.VerifyCode;
import com.benin.evolved.user.mapper.VerifyCodeMapper;
import com.benin.evolved.user.service.IVerifyCodeService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

/**
 * <p>
 * 服务实现类
 * </p>
 *
 * @author benin
 * @since 2024-03-20
 */
@Service
public class VerifyCodeServiceImpl extends ServiceImpl<VerifyCodeMapper, VerifyCode> implements IVerifyCodeService {

    @Override
    public boolean createVerifyCode(String mobile, String scene) {
        // todo 手机号是否有效
        if (StringUtils.isAnyBlank(mobile,scene)){
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "参数无效");
        }
        // 检索state不是2的记录
        QueryWrapper<VerifyCode> wrapper = new QueryWrapper<>();
        wrapper.eq("mobile", mobile).ne("state", 2);
        var activeCodeList = this.list(wrapper);
        // 检索到设置state为2，作废
        if (!activeCodeList.isEmpty()) {
            VerifyCode unCode = new VerifyCode();
            unCode.setState(2);
            for (VerifyCode verifyCode : activeCodeList) {
                QueryWrapper<VerifyCode> wrapper1 = new QueryWrapper<>();
                wrapper1.eq("id", verifyCode.getId());
                this.update(unCode, wrapper1);
            }
        }
        // 创建一个新的验证码
        VerifyCode newCode = new VerifyCode();
        newCode.setMobile(mobile);
        newCode.setVerifyCode(String.valueOf(RandomUtil.randomInt(1000, 9999)));
        newCode.setScene(scene);
        newCode.setState(0);
        newCode.setCreateTime(LocalDateTime.now());
        newCode.setExpiredTime(LocalDateTime.now().plusMinutes(10));
        this.save(newCode);
        // todo 测试验证码
        if (newCode != null)
            throw new BusinessException(ErrorCode.SUCCESS, newCode.getVerifyCode());
        return true;
    }

    @Override
    public boolean checkVerifyCode(String mobile, String code) {
        QueryWrapper<VerifyCode> wrapper = new QueryWrapper<>();
        wrapper.eq("mobile", mobile).eq("verifyCode", code).eq("state",0);
        var verityCode = this.getOne(wrapper);
        if (verityCode == null) {
            throw new BusinessException(ErrorCode.OPERATION_ERROR, "验证码无效");
        }
        if (verityCode.getExpiredTime().isBefore(LocalDateTime.now())) {
            throw new BusinessException(ErrorCode.OPERATION_ERROR, "验证码无效");
        }
        verityCode.setState(1);
        this.updateById(verityCode);
        if (verityCode.getScene().equals("editpwd"))
            throw new BusinessException(ErrorCode.SUCCESS, JwtUtils.generateCheckToken(verityCode.getMobile()));
        return true;
    }
}
