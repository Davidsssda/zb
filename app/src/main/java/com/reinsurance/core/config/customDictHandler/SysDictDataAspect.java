package com.reinsurance.core.config.customDictHandler;

import cn.hutool.core.util.ReflectUtil;
import cn.hutool.core.util.StrUtil;
import com.jd.lightning.common.core.domain.Result;
import com.jd.lightning.common.core.domain.entity.SysDictData;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 自定义字典处理
 */
@Aspect
@Component
public class SysDictDataAspect {

    @Around("execution(* com.jd.lightning.framework.controller.system.SysDictDataController.dictType(..)) && args(dictType)")
    public Object beforeDictType(ProceedingJoinPoint joinPoint, String dictType) throws Throwable {
        if (StrUtil.isNotBlank(dictType) && SysDict.BeanMethod.dictMethodMap.containsKey(dictType)) {
            SysDict.BeanMethod beanMethod = SysDict.BeanMethod.dictMethodMap.get(dictType);
            List<SysDictData> dictDataList = ReflectUtil.invoke(beanMethod.getBean(), beanMethod.getMethod(), dictType);
            return Result.success(dictDataList);
        }
        return joinPoint.proceed();
    }

}
