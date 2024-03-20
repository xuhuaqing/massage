package com.massageservice.service.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.massagecommon.entity.*;
import com.massagecommon.model.ExternalModel;
import com.massagecommon.model.ExternalUser;
import com.massagecommon.util.*;
import com.massagedao.mapper.AdminUserMapper;
import com.massagedao.mapper.BusinessMapper;
import com.massagedao.mapper.ExternalMapper;
import com.massagedao.mapper.UserMapper;
import com.massageservice.service.AdminUserService;
import com.massageservice.service.UserService;
import org.apache.commons.collections.MapUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.URL;
import java.net.URLConnection;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import static com.massagecommon.constant.Constants.*;
import static com.massagecommon.constant.MsgConstant.SUCCESS_MSG;
import static com.massagecommon.util.GenerateRandomCode.generNumCode;

/**
 * @author:WuShuang
 * @date:2020/5/4
 * @ver:1.0
 **/
@Service
public class AdminUserServiceImpl implements AdminUserService


{
    @Autowired
    private AdminUserMapper adminUserMapper;
    @Autowired
    private BusinessMapper businessMapper;
    @Autowired
    private ExternalMapper externalService;
    @Autowired
    private RedisUtil redisUtil;
    @Autowired
    private UserMapper userMapper;
    @Autowired
    private UserService userService;

    @Override
    public String adminLogin(AdminCommon adminCommon) {
        String md5 = Md5Util.getMD5(adminCommon.getPassWord());
        adminCommon.setPassWord(md5);
        Integer integer = adminUserMapper.adminLogin(adminCommon);
        if(integer > 0){
            return ResponseUtil.toClient(SUCCESS_ADMIN_CODE+"",SUCCESS_MSG);
        }
        return ResponseUtil.errorMsgToClient(PASSWORD_ERROR_CODE+"", PASSWORD_ERROR_MSG);

    }

    @Override
    public String changePassword(String oldPassword, String password, String rePassword) {
        Integer i = adminUserMapper.selectOldPas(Md5Util.getMD5(oldPassword));
        String sendMsg = (String) redisUtil.get("sendMsg");

        if(sendMsg.equals(oldPassword)){
            return ResponseUtil.toClient(ERROR_CODE+"","验证码错误！");
        }

        if(!password.equals(rePassword)){
            return ResponseUtil.toClient(ERROR_CODE+"","两次密码不一致！");
        }
        adminUserMapper.changePassword(Md5Util.getMD5(password));
        return ResponseUtil.toClient(SUCCESS_ADMIN_CODE + "", SUCCESS_MSG);
    }

    @Override
    public String findBusinessManage(Integer page, Integer pageSize,String name) {
        PageHelper.startPage(page,pageSize);
        Page<BusinessDTO> mapUserEntities =  adminUserMapper.findBusinessManage(name);
        return ResponseUtil.toClient(SUCCESS_ADMIN_CODE + "", SUCCESS_MSG, mapUserEntities, new HashMap<String,Object>(1) {
            {
                put("count", mapUserEntities.getTotal());
            }
        });
    }

    @Override
    public String deleteBusiness(String userId) {
        adminUserMapper.deleteBusiness(userId);
        adminUserMapper.deleteEq(userId);
        return ResponseUtil.toClient(SUCCESS_ADMIN_CODE + "", SUCCESS_MSG);
    }

    @Override
    public String businessAdd(BusinessDTO businessDTO) {
        adminUserMapper.businessAdd(businessDTO);
        return ResponseUtil.toClient(SUCCESS_ADMIN_CODE + "", SUCCESS_MSG);

    }

    @Override
    public String updateBusiness(BusinessDTO businessDTO) {
        adminUserMapper.updateBusiness(businessDTO);
        return ResponseUtil.toClient(SUCCESS_ADMIN_CODE + "", SUCCESS_MSG);

    }

    @Override
    public String findOneClassification(Integer page, Integer pageSize, String projectId) {
        PageHelper.startPage(page,pageSize);
        Page<ProjectEntity.ProjectFour> mapUserEntities =  adminUserMapper.findOneClassification(projectId);
        return ResponseUtil.toClient(SUCCESS_ADMIN_CODE + "", SUCCESS_MSG, mapUserEntities, new HashMap<String,Object>(1) {
            {
                put("count", mapUserEntities.getTotal());
            }
        });
    }

    @Override
    public String updOneClassification(String projectId, String projectImg) {
        adminUserMapper.updOneClassification(projectId,projectImg);
        return ResponseUtil.toClient(SUCCESS_ADMIN_CODE + "", SUCCESS_MSG);
    }

    @Override
    public String showClassification(String projectId) {
        ProjectEntity.ProjectFour projectFour =  adminUserMapper.showClassification(projectId);
        return ResponseUtil.toClient(SUCCESS_ADMIN_CODE + "", SUCCESS_MSG,projectFour);
    }

    @Override
    public String updateClassificationProject(ProjectEntity.ProjectFour projectFour) {
        adminUserMapper.updateClassificationProject(projectFour);
        return ResponseUtil.toClient(SUCCESS_ADMIN_CODE + "", SUCCESS_MSG);
    }

    @Override
    public String findEquipment(String equipmentId, Integer page, Integer pageSize, String merchantId) {
        Map<String, String> xiaoshudian_ = redisUtil.entries("xiaoshudian_");
        if(MapUtils.isEmpty(xiaoshudian_)){
            return ResponseUtil.successToClient();
        }
      /*  List<EquipmentEntity.EquipmentDTO> collect1 = xiaoshudian_.values().stream().map(
                item -> {
                    EquipmentEntity.EquipmentDTO equipmentDTO = new EquipmentEntity.EquipmentDTO();

                    String id = getString1(item, "ID=");
                    equipmentDTO.setEquipmentId(id);

                    //当前设备使用时间
                    String vta = getString1(item, "VTA=");
                    equipmentDTO.setCustomTime(vta);
                    equipmentDTO.setAddress(getAddress(id));
                    return equipmentDTO;
                }
        ).collect(Collectors.toList());*/

        Page<EquipmentEntity.EquipmentDTO> equipment = adminUserMapper.findEquipment(equipmentId, merchantId);

        return ResponseUtil.toClient(SUCCESS_ADMIN_CODE + "", SUCCESS_MSG, equipment, new HashMap<String,Object>(1) {
            {
                put("count", equipment.size());
            }
        });
    }

    private String getString1(String string,String reg){
        String regex ="(?<=(" + reg + ")).*?(?=(,))";
        String result = "";
        Pattern p = Pattern.compile(regex);//将给定的正则表达式编译到模式中。
        Matcher m = p.matcher(string);//创建匹配给定输入与此模式的匹配器。
        while (m.find()) {
            result = m.group();
        }
        return result;
    }

    private String getAddress(String id){
        Object o = redisUtil.get("ip" + id);
        if(o!= null){
            String string = o.toString();
            System.err.println("id="+id);
            String addressByIp = AddressUtil.getAddressByIp(string);
            JSONObject jsonObject1 = JSONObject.parseObject(addressByIp);
            if(jsonObject1 != null){
                JSONObject result = jsonObject1.getJSONObject("result");
                String province = result.getString("lng");
                String city = result.getString("lat");
                return getAddressNameByGeocoder1(province+","+city);
            }
        }
        return "";
    }


    /**
     * 获取地理位置名称
     *
     * param location
     *            经纬度坐标,经度在前,纬度在后，经纬度间以“,”分割
     * return
     */
    public static String getAddressNameByGeocoder1(String location) {
        String jsonString = sendGet(getRegeoUrl(location));
        System.err.println(jsonString);
        try{
            JSONObject jsonObject = JSONObject.parseObject(jsonString);
            String addressName = jsonObject.getJSONObject("regeocode").getString("formatted_address");
            return addressName;
        }catch (Exception e){
            return "";
        }

    }

    /**
     * 向指定URL发送GET方法的请求
     *
     * param url
     *            发送请求的URL
     * return URL 所代表远程资源的响应结果
     */
    public static String sendGet(String url) {
        String result = "";
        BufferedReader in = null;
        try {
            String urlNameString = url;
            URL realUrl = new URL(urlNameString);
            // 打开和URL之间的连接
            URLConnection connection = realUrl.openConnection();
            // 设置通用的请求属性
            connection.setRequestProperty("accept", "*/*");
            connection.setRequestProperty("connection", "Keep-Alive");
            connection.setRequestProperty("user-agent", "Mozilla/4.0 (compatible; MSIE 6.0; Windows NT 5.1;SV1)");
            // 建立实际的连接
            connection.connect();
            // 定义 BufferedReader输入流来读取URL的响应
            in = new BufferedReader(new InputStreamReader(connection.getInputStream(), "UTF-8"));
            String line;
            while ((line = in.readLine()) != null) {
                result += line;
            }
        } catch (Exception e) {
            return null;
        } finally { // 使用finally块来关闭输入流
            try {
                if (in != null) {
                    in.close();
                }
            } catch (Exception e2) {
                e2.printStackTrace();
            }
        }
        return result;
    }


    /**
     * 逆地理编码url
     *
     * param location
     *            经纬度坐标,经度在前,纬度在后，经纬度间以“,”分割
     * return
     */
    public static String getRegeoUrl(String location) {
        return "http://restapi.amap.com/v3/geocode/regeo?location=" + location
                + "&key=17479d86c0c6a0305024e1142351a0a4";
    }



    @Override
    public String upEquipment(String equipmentId, String status) {
        //启用
        String xiaoshudian_ = (String) redisUtil.get(equipmentId);
        String qsn = getString1(xiaoshudian_, "QSN=");
        String durationTime = null;
        if(StringUtils.equals(status,"1")){
            durationTime = "500";
            String value1 = "{ID="+equipmentId+",QSN="+qsn+",VTA=500,VTB=4000000,VTC=0}";
            redisUtil.set(equipmentId,value1);
        }else {
            durationTime = "0";
            String value1 = "{ID="+equipmentId+",QSN="+qsn+",VTA=0,VTB=4000000,VTC=0}";
            redisUtil.set(equipmentId,value1);
        }
        adminUserMapper.upEquipment(equipmentId,durationTime);
        return ResponseUtil.toClient(SUCCESS_ADMIN_CODE + "", SUCCESS_MSG);
    }

    @Override
    public String addEquipment(EquipmentEntity.EquipmentDTO equipmentDTO) {

        String value1 = "{ID="+equipmentDTO.getEquipmentId()+",QSN=nnnnnnnnxhq,VTA="+equipmentDTO.getCustomTime()+",VTB="+generNumCode(6)+",VTC=0}";

        redisUtil.set(equipmentDTO.getEquipmentId(),value1);

        redisUtil.hSet("xiaoshudian_",equipmentDTO.getEquipmentId(),value1);

        adminUserMapper.addEquipment(equipmentDTO);

        return ResponseUtil.toClient(SUCCESS_ADMIN_CODE + "", SUCCESS_MSG);

    }




    private UserEntity registerUser(UserEntity business){
        UserEntity admin = new UserEntity();
        admin.setUserName("admin");
        admin.setUserPhone(business.getUserPhone());
        userMapper.register(admin);
        return userMapper.isRegister1(admin);
    }

    @Override
    public String businessList() {
        List<BusinessEntity> businessEntities = businessMapper.businessList("","");
        return ResponseUtil.toClient(SUCCESS_ADMIN_CODE + "", SUCCESS_MSG,businessEntities);
    }

    @Override
    public String updEquipment(EquipmentEntity.EquipmentDTO equipmentDTO) {
        String xiaoshudian_ = (String) redisUtil.get(equipmentDTO.getEquipmentId());
        String qsn = getString1(xiaoshudian_, "QSN=");
        String vtb = getString1(xiaoshudian_, "VTB=");

        String value1 = "{ID="+equipmentDTO.getEquipmentId()+",QSN="+qsn+",VTA="+equipmentDTO.getCustomTime()+",VTB="+vtb+",VTC=0}";

        redisUtil.set(equipmentDTO.getEquipmentId(),value1);
        redisUtil.hSet("xiaoshudian_",equipmentDTO.getEquipmentId(),value1);

        adminUserMapper.upEquipment(equipmentDTO.getEquipmentId(),equipmentDTO.getCustomTime());
        return ResponseUtil.toClient(SUCCESS_ADMIN_CODE + "", SUCCESS_MSG);
    }

    @Override
    public String findOrder(String orderName, Integer page, Integer pageSize, String userId, String projectName, Integer isPrivate) {
        if(Objects.equals(isPrivate,1)){
            List<Map<String, String>> businessEqList = externalService.getBusinessEqList(userId);
            if(CollectionUtils.isEmpty(businessEqList)){
                return ResponseUtil.toClient(SUCCESS_ADMIN_CODE + "", SUCCESS_MSG);
             }
            List<String> device_number = businessEqList.stream().map(
                    s -> s.get("device_number")
            ).collect(Collectors.toList());
            PageHelper.startPage(page,pageSize);
            Page<ExternalUser> mapUserEntities =  adminUserMapper.findPrivateOrder(orderName,userId,projectName,device_number);
            return ResponseUtil.toClient(SUCCESS_ADMIN_CODE + "", SUCCESS_MSG, mapUserEntities, new HashMap<String,Object>(1) {
                {
                    put("count", mapUserEntities.getTotal());
                }
            });
        }
        PageHelper.startPage(page,pageSize);
        Page<OrderEntity> mapUserEntities =  adminUserMapper.findOrder(orderName,userId,projectName);
        return ResponseUtil.toClient(SUCCESS_ADMIN_CODE + "", SUCCESS_MSG, mapUserEntities, new HashMap<String,Object>(1) {
            {
                put("count", mapUserEntities.getTotal());
            }
        });
    }

    @Override
    public String exportExcelByUser(String[] id) {
        List<OrderEntity> orderEntities = adminUserMapper.exportExcelByUser(id);
        return ResponseUtil.toClient(SUCCESS_ADMIN_CODE + "",orderEntities);
    }

    @Override
    public String updateOrder(String id, String totalTimes, String field, String userName) {
        if(field.equals("userName")){
            adminUserMapper.updateName(totalTimes,userName);
            adminUserMapper.updateOrderName(id,totalTimes,userName);
            return ResponseUtil.toClient(SUCCESS_ADMIN_CODE + "", SUCCESS_MSG);
        }
        adminUserMapper.updateOrder(id,totalTimes);
        return ResponseUtil.toClient(SUCCESS_ADMIN_CODE + "", SUCCESS_MSG);
    }

    @Override
    public String settleBusiness(String userId) {
        adminUserMapper.settleBusiness(userId);
        return ResponseUtil.toClient(SUCCESS_ADMIN_CODE + "", SUCCESS_MSG);
    }

    @Override
    public String exportExcelByTeacherManage(String date, String[] userId) {
        String endDate = "";
        if(!StringUtils.isNotEmpty(date)){
            SimpleDateFormat sdf=new SimpleDateFormat("yyyy-MM-dd");
            Calendar calendar1=Calendar.getInstance();
            calendar1.set(Calendar.DAY_OF_MONTH, 1);
            date = sdf.format(calendar1.getTime());
            endDate = sdf.format(new Date());
        }else {
            String[] split = date.split(" - ");
            date = split[0];
            endDate = split[1];
        }
        List<TeacherOrderDTO> teacherOrderDTOS =  adminUserMapper.exportExcelByTeacherManage(date,endDate,userId);
        return ResponseUtil.successToClient(teacherOrderDTOS);
    }

    @Override
    public String exportExcelByBusinessManage(String date, String[] userId) {
        String endDate = "";
        if(!StringUtils.isNotEmpty(date)){
            SimpleDateFormat sdf=new SimpleDateFormat("yyyy-MM-dd");
            Calendar calendar1=Calendar.getInstance();
            calendar1.set(Calendar.DAY_OF_MONTH, 1);
            date = sdf.format(calendar1.getTime());
            endDate = sdf.format(new Date());
        }else {
            String[] split = date.split(" - ");
            date = split[0];
            endDate = split[1];
        }
        List<TeacherOrderDTO.BusinessOrderDTO> businessOrderDTOS =  adminUserMapper.exportExcelByBusinessManage(date,endDate,userId);

        return ResponseUtil.successToClient(businessOrderDTOS);

    }

    @Override
    public String deleteOrder(String id) {
        adminUserMapper.deleteOrder(id);
        return ResponseUtil.successToClient();
    }

    @Override
    public String exportExcelByBusinessManageAchievement(String date, String[] userId) {
        String endDate = "";
        if(!StringUtils.isNotEmpty(date)){
            SimpleDateFormat sdf=new SimpleDateFormat("yyyy-MM-dd");
            Calendar calendar1=Calendar.getInstance();
            calendar1.set(Calendar.DAY_OF_MONTH, 1);
            date = sdf.format(calendar1.getTime());
            endDate = sdf.format(new Date());
        }else {
            String[] split = date.split(" - ");
            date = split[0];
            endDate = split[1];
        }
       List<TeacherOrderDTO> teacherOrderDTOS =  adminUserMapper.exportExcelByBusinessManageAchievement(date,endDate,userId);
        return ResponseUtil.successToClient(teacherOrderDTOS);
    }

    @Override
    public String findProvincial(Integer page, Integer pageSize) {
        PageHelper.startPage(page,pageSize);
        Page<ProvincialEntity> mapUserEntities =  adminUserMapper.findProvincial();
        return ResponseUtil.toClient(SUCCESS_ADMIN_CODE + "", SUCCESS_MSG, mapUserEntities, new HashMap<String,Object>(1) {
            {
                put("count", mapUserEntities.getTotal());
            }
        });
    }

    @Override
    public String findRangeList(Integer page, Integer pageSize, String id) {
        PageHelper.startPage(page,pageSize);
        Page<RangeDTO> rangeDTOS =  adminUserMapper.findRangeList(id);
        return ResponseUtil.toClient(SUCCESS_ADMIN_CODE + "", SUCCESS_MSG, rangeDTOS, new HashMap<String,Object>(1) {
            {
                put("count", rangeDTOS.getTotal());
            }
        });
    }

    @Override
    public String updateRange(String id, String value, String field) {
        adminUserMapper.updateRange(id,value,field);
        return null;
    }

    @Override
    public String updatePrivate(String userId) {
        adminUserMapper.updatePrivate(userId);
        return ResponseUtil.toClient(SUCCESS_ADMIN_CODE + "", SUCCESS_MSG);
    }
    private final static String testUrl = "https://api-ck-prod.medlander.com";

    @Override
    public String findPrivateEquipment(Integer page) {
        long time = System.currentTimeMillis() / 1000;
        String replace = UUID.randomUUID().toString().replace("-", "");
        String replace1 = UUID.randomUUID().toString().replace("-", "");
        TreeMap<String, Object> params = new TreeMap<>();
        params.put("page", page);
        ExternalModel externalModel = getString(time, replace, replace1, params, testUrl + "/jlapi/external/device_list");
        if (!ExternalModel.isSucc(externalModel.getCode())) {
            return ResponseUtil.errorMsgToClient(externalModel.getNote());
        }
        Object data = externalModel.getData();
        Map maps = JSON.parseObject(data.toString(), Map.class);
        Object list = maps.get("list");
        List<Map> maps1 = JSON.parseArray(list.toString(), Map.class);
        for (Map map : maps1) {
            String device_number = (String) map.get("device_number");
           String name =  externalService.getBusinessNameByEqId(device_number);
           if(StringUtils.isBlank(name)){
               map.put("name","无商家！");
           }else {
               map.put("name",name);
           }
        }
        return ResponseUtil.toClient(SUCCESS_ADMIN_CODE + "", SUCCESS_MSG, maps1);
    }

    @Override
    public String startEq(String device_number, String status) {
        if(Objects.equals(status,"1")){
            long time = System.currentTimeMillis() / 1000;
            String replace = UUID.randomUUID().toString().replace("-", "");
            String replace1 = UUID.randomUUID().toString().replace("-", "");
            TreeMap<String, Object> params = new TreeMap<>();
            params.put("device_code", device_number);
            params.put("authorization_required",1);
            params.put("expire_time",String.valueOf(new Date().getTime()/1000));
            ExternalModel externalModel = getString(time, replace, replace1, params, testUrl + "/external/set-device-auth");
            if (!ExternalModel.isSucc(externalModel.getCode())) {
                return ResponseUtil.errorMsgToClient(externalModel.getNote());
            }
        } else if(Objects.equals(status,"0")){
            long time = System.currentTimeMillis() / 1000;
            String replace = UUID.randomUUID().toString().replace("-", "");
            String replace1 = UUID.randomUUID().toString().replace("-", "");
            TreeMap<String, Object> params = new TreeMap<>();
            params.put("device_code", device_number);
            params.put("authorization_required",0);
            ExternalModel externalModel = getString(time, replace, replace1, params, testUrl + "/external/set-device-auth");
            if (!ExternalModel.isSucc(externalModel.getCode())) {
                return ResponseUtil.errorMsgToClient(externalModel.getNote());
            }
        }
        return ResponseUtil.toClient(SUCCESS_ADMIN_CODE + "", SUCCESS_MSG);
    }

    @Override
    public String privateAddEquipment(String equipmentId, String userName) {
        List<Map<String, String>> businessEqList = externalService.getBusinessEqList(userName);
        for (Map<String, String> stringStringMap : businessEqList) {
            String device_number = stringStringMap.get("device_number");
            if(Objects.equals(device_number,equipmentId)){
                return ResponseUtil.toClient(ERROR_OPERATION_CODE + "", "该设备已有商家！");
            }
        }
        externalService.privateAddEquipment(equipmentId,userName);
        return ResponseUtil.toClient(SUCCESS_ADMIN_CODE + "", SUCCESS_MSG);
    }

    @Override
    public String addClassificationProject(ProjectEntity.ProjectFour projectFour) {
        projectFour.setProjectId(UUID.randomUUID().toString().replace("-",""));
        adminUserMapper.addClassificationProject(projectFour);
        return ResponseUtil.toClient(SUCCESS_ADMIN_CODE + "", SUCCESS_MSG);
    }

    @Override
    public String deleteClassification(String projectId) {
        adminUserMapper.deleteClassification(projectId);
        return ResponseUtil.toClient(SUCCESS_ADMIN_CODE + "", SUCCESS_MSG);    }

    private ExternalModel getString(long time, String replace, String replace1, TreeMap<String, Object> params, String s2) {
        String sign = SignUtils.getSign(params, time, replace, replace1);
        params.put("sign", sign);
        String s = HttpRequestUtil.httpPost(s2, JSON.toJSONString(params));
        System.err.println("设备返回："+s);
        ExternalModel externalModel = ExternalModel.parse(s);
        return externalModel;
    }
}
