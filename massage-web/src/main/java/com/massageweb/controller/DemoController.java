package com.massageweb.controller;

import com.massagecommon.entity.Demo;
import com.massagecommon.util.RedisUtil;
import com.massagecommon.util.ResponseUtil;
import com.massagedao.mapper.AdminUserMapper;
import com.massageservice.service.AdminUserService;
import com.massageservice.service.DemoService;
import net.sf.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * @author:WuShuang
 * @date:2020/2/27
 * @ver:1.0
 **/
@RestController
/*@RequestMapping("/facService/")*/
public class DemoController {

    @Autowired
    private AdminUserMapper adminUserMapper;

    @Autowired
    private AdminUserService adminUserService;
/*

    @RequestMapping("facStatus")
    public String facStatus(HttpServletRequest request){
        int contentLength = request.getContentLength();
        System.err.println("长度 = "+contentLength);
        Map map = request.getParameterMap();
        Set set = map.entrySet();
        Map.Entry entry = (Map.Entry) set.iterator().next();
        String key = entry.getKey().toString();
        System.err.println("key = "+key);
        String [] tmp = (String[]) entry.getValue();
        String value = "";
        if (tmp.length > 0) {
            value = tmp[0];
        } else {
            System.err.println("value 为空");
        }
        System.err.println("value = "+value);
        return "ok";
    };


    @RequestMapping(value = "facTest/{key}/{value}")
    public String facStatus(@PathVariable("key") String key, @PathVariable("value") String value) throws Exception {
        System.err.println("key" + key);
        System.err.println("value" + value);
        return "ok";
    }
*/


    @Autowired
    private RedisUtil redisUtil;

    @RequestMapping("xhq")
    public void test() {
        List<String> ltTIme = adminUserMapper.findLtTIme();
        for (String s : ltTIme) {
            adminUserService.upEquipment(s,"0");
        }
    }
}