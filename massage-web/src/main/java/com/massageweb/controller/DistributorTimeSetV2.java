package com.massageweb.controller;

import com.massagecommon.entity.UserEntity;
import com.massagecommon.util.ResponseUtil;
import com.massagedao.mapper.UserMapper;
import lombok.Data;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.math.NumberUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Objects;

@RestController
@RequestMapping("/distributorTime/")
public class DistributorTimeSetV2 {
    private static final Logger log = LoggerFactory.getLogger(DistributorTimeSetV2.class);
    @Autowired
    private UserMapper userMapper;

    @PostMapping("updateTime")
    public String updateTime(String id, String timeTotal) {
        if (!NumberUtils.isCreatable(timeTotal)) {
            return ResponseUtil.toClient("10006", "请输入数字！");
        }
        userMapper.updateDistributorTime(id, Long.valueOf(timeTotal));
        return ResponseUtil.toClient("0", "SUCCESS");
    }

    @PostMapping("getDistributorTime")
    public String getDistributorTime(@RequestBody DistributorTimeModel distributorTimeModel) {
        log.info("param in distributorTimeModel:{}", distributorTimeModel);
        UserEntity parentUser = userMapper.getParentUser(distributorTimeModel.getId());
        if (Objects.nonNull(parentUser) && StringUtils.isNotBlank(parentUser.getTeacherParentId())) {
            Long distributorTime = userMapper.getDistributorTime(parentUser.getTeacherParentId());
            return ResponseUtil.successToClient(distributorTime);
        }
        Long distributorTime = userMapper.getDistributorTime(distributorTimeModel.getId());
        return ResponseUtil.successToClient(distributorTime);
    }

    @Data
    static class DistributorTimeModel {
        private String id;
        private String timeTotal;
    }
}
