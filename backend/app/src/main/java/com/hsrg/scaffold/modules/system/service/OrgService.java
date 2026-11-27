package com.hsrg.scaffold.modules.system.service;

import com.hsrg.scaffold.modules.system.entity.SysOrg;

import java.util.List;

public interface OrgService {

    List<SysOrg> queryTreeList();

    List<SysOrg> queryMyOrgTreeList();

    List<SysOrg> queryOrgTreeSync(String parentId);

    SysOrg getById(String id);

    void add(SysOrg org);

    void edit(SysOrg org);

    void move(String id, String parentId);

    void delete(String id);

    void deleteBatch(List<String> ids);

    List<SysOrg> searchBy(String keyWord);

    List<SysOrg> listAll();
}
