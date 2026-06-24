package com.example.cloud.dms.controller;

import com.example.cloud.dms.dto.DictDTO;
import com.example.cloud.dms.service.DictService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/sql/dict")
public class DictController {

    @Autowired
    private DictService dictService;

    @GetMapping("/{dictType}")
    public List<DictDTO> getDict(@PathVariable("dictType") String dictType) {
        return dictService.getDictByType(dictType);
    }

    @PostMapping("/update")
    public String update(@RequestBody DictDTO dto) {
        dictService.updateDict(dto);
        return "success";
    }

    @PostMapping("/delete")
    public String delete(Long dictId) {
        dictService.deleteDict(dictId);
        return "success";
    }

    @PostMapping("/add")
    public String add(@RequestBody DictDTO dto) {
        dictService.addDict(dto);
        return "success";
    }
}
