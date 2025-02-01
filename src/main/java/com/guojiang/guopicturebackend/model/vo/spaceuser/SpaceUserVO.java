package com.guojiang.guopicturebackend.model.vo.spaceuser;

import com.baomidou.mybatisplus.annotation.TableField;
import com.guojiang.guopicturebackend.model.entity.SpaceUser;
import com.guojiang.guopicturebackend.model.vo.space.SpaceVO;
import com.guojiang.guopicturebackend.model.vo.user.MaskedUserVO;
import lombok.Data;
import org.springframework.beans.BeanUtils;

import java.io.Serializable;
import java.util.Date;

@Data
public class SpaceUserVO implements Serializable {

    @TableField(exist = false)
    private static final long serialVersionUID = -8832426017476457625L;

    /**
     * id
     */
    private Long id;

    /**
     * 空间 id
     */
    private Long spaceId;

    /**
     * 用户 id
     */
    private Long userId;

    /**
     * 空间角色：viewer/editor/admin
     */
    private String spaceRole;

    /**
     * 创建时间
     */
    private Date createTime;

    /**
     * 更新时间
     */
    private Date updateTime;

    /**
     * 这个空间的脱敏用户信息
     */
    private MaskedUserVO user;

    /**
     * 空间信息
     */
    private SpaceVO space;

    /**
     * 封装类转对象
     *
     * @param spaceUserVO
     * @return
     */
    public static SpaceUser voToObj(SpaceUserVO spaceUserVO) {
        if (spaceUserVO == null) {
            return null;
        }
        SpaceUser spaceUser = new SpaceUser();
        BeanUtils.copyProperties(spaceUserVO, spaceUser);
        return spaceUser;
    }
}
