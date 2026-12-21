package com.hsrg.system.filedesk.service;

import com.hsrg.system.filedesk.entity.Propertie;
import com.hsrg.system.filedesk.repository.PropertieRepository;
import com.hsrg.system.filedesk.util.SecurityUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.HexFormat;
import java.util.Map;

/**
 * 网盘系统信息服务：运行环境、健康检查与公告管理。
 */
@Service
@Slf4j
public class SystemService {

    private final PropertieRepository propertieRepository;

    public SystemService(PropertieRepository propertieRepository) {
        this.propertieRepository = propertieRepository;
    }

    public String osInfo() {
        SecurityUtils.requireBrowse();
        return System.getProperty("os.name") + " " + System.getProperty("os.version")
                + " / Java " + System.getProperty("java.version");
    }

    public String ping() {
        return "pong";
    }

    public Map<String, String> noticeMd5() {
        String notice = readNotice();
        String md5 = md5(notice);
        return Map.of("md5", md5);
    }

    public String noticeContext() {
        return readNotice();
    }

    @Transactional
    public void updateNotice(String content) {
        SecurityUtils.requireBrowse();
        String key = noticeKey();
        Propertie p = propertieRepository.findById(key).orElseGet(() -> {
            Propertie n = new Propertie();
            n.setPropertieKey(key);
            return n;
        });
        p.setPropertieValue(content);
        propertieRepository.save(p);
        String md5Key = key + ":md5";
        Propertie md5 = propertieRepository.findById(md5Key).orElseGet(() -> {
            Propertie n = new Propertie();
            n.setPropertieKey(md5Key);
            return n;
        });
        md5.setPropertieValue(md5(content));
        propertieRepository.save(md5);
    }

    private String readNotice() {
        SecurityUtils.requireBrowse();
        return propertieRepository.findById(noticeKey()).map(Propertie::getPropertieValue).orElse("");
    }

    private String noticeKey() {
        return "notice:" + SecurityUtils.currentOrgId();
    }

    private String md5(String s) {
        try {
            MessageDigest md = MessageDigest.getInstance("MD5");
            return HexFormat.of().formatHex(md.digest(s.getBytes(StandardCharsets.UTF_8)));
        } catch (Exception e) {
            return "";
        }
    }
}
