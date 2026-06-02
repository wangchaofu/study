package com.example.cloud.dms.fnData.controller;

import com.example.cloud.dms.common.config.ApiCode;
import com.example.cloud.common.web.ResponseInfo;
import com.example.cloud.dms.fnData.service.CmbGroupService;
import com.example.cloud.dms.fnData.dto.CmbGroupDto;
import com.example.cloud.dms.fnData.dto.CommonDto;
import com.example.cloud.dms.fnData.dto.KVDto;
import com.github.pagehelper.PageHelper;
import io.swagger.v3.oas.annotations.parameters.RequestBody;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/cmbGroup")
public class CmbGroupController {

    @Autowired
    private CmbGroupService cmbGroupService;

    private final int DEFAULT_PAGE_NUM = 1;
    private final int DEFAULT_PAGE_SIZE = 10;

    private static final Logger logger = LoggerFactory.getLogger(CmbGroupController.class);

    //获取组合列表
    @PostMapping("/getCmbList")
    public ResponseInfo getCmbList(@RequestBody(required = false) CommonDto dto){
        ResponseInfo responseInfo = new ResponseInfo();
        responseInfo.setCode(ApiCode.SUCCESS);
        responseInfo.setMessage(ApiCode.MSG_SUCCESS);
        if (dto == null){
            dto = new CommonDto();
        }
        dto.setPageNum(dto.getPageNum()!= 0 ? dto.getPageNum():DEFAULT_PAGE_NUM);
        dto.setPageSize(dto.getPageSize()!= 0 ? dto.getPageSize():DEFAULT_PAGE_SIZE);
        PageHelper.startPage(dto.getPageNum(),dto.getPageSize(),false);
        List<KVDto> list = cmbGroupService.getCmbList(dto);
        responseInfo.setMessage(ApiCode.MSG_SUCCESS);
        responseInfo.setData(list);
        return responseInfo;
    }

    // 查询对应的组合群信息
    @PostMapping("/descList")
    public ResponseInfo descList(@RequestBody(required = false) CmbGroupDto cmbGroupDto){
        ResponseInfo responseInfo = new ResponseInfo();
        responseInfo.setCode(ApiCode.SUCCESS);
        responseInfo.setMessage(ApiCode.MSG_SUCCESS);
        logger.info("查询对应的组合群信息开始");
        List<CmbGroupDto> cmbGroupDescList = cmbGroupService.descList(cmbGroupDto);
        List<String> result = (cmbGroupDto.getNodeName() != null )?
        cmbGroupDescList.stream().map(CmbGroupDto::getNodeName).collect(Collectors.toList()) :
        cmbGroupDescList.stream().map(CmbGroupDto::getNodeId).collect(Collectors.toList());
        responseInfo.setMessage(ApiCode.MSG_SUCCESS);
        responseInfo.setData(result);
        return responseInfo;
    }
}
