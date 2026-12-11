package com.hsrg.system.modules.system.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hsrg.system.modules.system.entity.SysOrg;

import java.util.List;

public interface SysOrgService extends IService<SysOrg> {

    List<SysOrg> queryTreeList();

    void addOrg(SysOrg org);

    void editOrg(SysOrg org);

    void moveOrg(String id, String parentId);

    void deleteOrg(String id);
}
