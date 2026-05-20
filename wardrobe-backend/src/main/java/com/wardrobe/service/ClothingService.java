package com.wardrobe.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.wardrobe.common.Result;
import com.wardrobe.entity.Clothing;
import com.wardrobe.mapper.ClothingMapper;
import cn.hutool.core.io.FileUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * 衣物业务层
 */
@Service
public class ClothingService {

    @Autowired
    private ClothingMapper clothingMapper;

    @Value("${file.upload.path}")
    private String uploadPath;

    /**
     * 获取衣物列表
     */
    public Result getClothingList(Long userId, String type, Integer page, Integer pageSize) {
        // 构建查询条件
        LambdaQueryWrapper<Clothing> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Clothing::getUserId, userId);
        if (type != null && !type.isEmpty()) {
            wrapper.eq(Clothing::getType, type);
        }
        wrapper.orderByDesc(Clothing::getCreateTime);

        // 分页查询
        Page<Clothing> pageParam = new Page<>(page, pageSize);
        IPage<Clothing> pageResult = clothingMapper.selectPage(pageParam, wrapper);

        Map<String, Object> data = new HashMap<>();
        data.put("list", pageResult.getRecords());
        data.put("total", pageResult.getTotal());
        data.put("page", page);
        data.put("pageSize", pageSize);

        return Result.success(data);
    }

    /**
     * 获取衣物详情
     */
    public Result getClothingDetail(Long id, Long userId) {
        Clothing clothing = clothingMapper.selectById(id);
        if (clothing == null) {
            return Result.error("衣物不存在");
        }
        if (!clothing.getUserId().equals(userId)) {
            return Result.error("无权访问");
        }
        return Result.success(clothing);
    }

    /**
     * 添加衣物
     */
    public Result addClothing(Clothing clothing) {
        int result = clothingMapper.insert(clothing);
        if (result > 0) {
            return Result.success("添加成功", clothing);
        } else {
            return Result.error("添加失败");
        }
    }

    /**
     * 更新衣物
     */
    public Result updateClothing(Clothing clothing, Long userId) {
        Clothing existClothing = clothingMapper.selectById(clothing.getId());
        if (existClothing == null) {
            return Result.error("衣物不存在");
        }
        if (!existClothing.getUserId().equals(userId)) {
            return Result.error("无权修改");
        }

        int result = clothingMapper.updateById(clothing);
        if (result > 0) {
            return Result.success("更新成功", clothing);
        } else {
            return Result.error("更新失败");
        }
    }

    /**
     * 删除衣物
     */
    public Result deleteClothing(Long id, Long userId) {
        Clothing clothing = clothingMapper.selectById(id);
        if (clothing == null) {
            return Result.error("衣物不存在");
        }
        if (!clothing.getUserId().equals(userId)) {
            return Result.error("无权删除");
        }

        int result = clothingMapper.deleteById(id);
        if (result > 0) {
            return Result.success("删除成功", null);
        } else {
            return Result.error("删除失败");
        }
    }

    /**
     * 上传衣物图片
     */
    public Result uploadImage(MultipartFile file, Long userId) {
        if (file.isEmpty()) {
            return Result.error("请选择文件");
        }

        try {
            // 生成唯一文件名
            String originalFilename = file.getOriginalFilename();
            String extension = FileUtil.extName(originalFilename);
            String newFileName = UUID.randomUUID().toString() + "." + extension;

            // 创建上传目录
            File uploadDir = new File(uploadPath);
            if (!uploadDir.exists()) {
                uploadDir.mkdirs();
            }

            // 保存文件
            File destFile = new File(uploadDir, newFileName);
            file.transferTo(destFile);

            // 返回访问URL
            String fileUrl = "/upload/" + newFileName;
            Map<String, String> data = new HashMap<>();
            data.put("url", fileUrl);

            return Result.success("上传成功", data);
        } catch (IOException e) {
            e.printStackTrace();
            return Result.error("上传失败：" + e.getMessage());
        }
    }

    /**
     * 获取衣橱统计
     */
    public Result getClothingStats(Long userId) {
        LambdaQueryWrapper<Clothing> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Clothing::getUserId, userId);

        List<Clothing> allClothing = clothingMapper.selectList(wrapper);
        long total = allClothing.size();

        // 统计分类数量
        Map<String, Long> categoryCount = new HashMap<>();
        for (Clothing clothing : allClothing) {
            String type = clothing.getType();
            categoryCount.put(type, categoryCount.getOrDefault(type, 0L) + 1);
        }

        Map<String, Object> data = new HashMap<>();
        data.put("total", total);
        data.put("categories", categoryCount.size());
        data.put("categoryCount", categoryCount);

        return Result.success(data);
    }

    /**
     * 获取最近添加的衣物
     */
    public Result getRecentClothing(Long userId, Integer limit) {
        LambdaQueryWrapper<Clothing> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Clothing::getUserId, userId);
        wrapper.orderByDesc(Clothing::getCreateTime);
        wrapper.last("LIMIT " + (limit != null ? limit : 5));

        List<Clothing> recentClothing = clothingMapper.selectList(wrapper);
        return Result.success(recentClothing);
    }
}
