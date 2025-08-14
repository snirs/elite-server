package com.spear.avipoker.service.impl;

import com.spear.avipoker.service.AvatarService;
import com.spear.avipoker.service.dto.AvatarDTO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.ResourcePatternResolver;
import org.springframework.stereotype.Service;
import org.springframework.util.ResourceUtils;

import java.util.ArrayList;
import java.util.List;

/**
 * Created by Igor on 07/12/2020.
 */
@Service
public class AvatarServiceImpl implements AvatarService {

    protected static final Logger log = LoggerFactory.getLogger(AvatarServiceImpl.class);
    @Autowired
    ResourcePatternResolver resourcePatternResolver;

    @Override
    public List<AvatarDTO> getAllAvatars() {

        List<AvatarDTO> list = new ArrayList<>();
        try {
            Resource[] resources = resourcePatternResolver.getResources("/avatars/*.png");
            for (Resource resource: resources){

                AvatarDTO avatarDTO = new AvatarDTO();
                avatarDTO.setAvatarId(Integer.parseInt(resource.getFilename().replace(".png","")));
                avatarDTO.setUrl("avatars/" + avatarDTO.getAvatarId() + ".png");

                list.add(avatarDTO);

            }

        }
        catch (Exception ex)
        {
            log.error("Cannot read avatar files", ex);
        }

       return list;
    }
}
