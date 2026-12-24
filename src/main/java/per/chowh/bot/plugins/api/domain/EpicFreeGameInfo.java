package per.chowh.bot.plugins.api.domain;

import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import per.chowh.bot.common.domain.BaseEntity;

import java.util.Date;

/**
 * @author : Chowhound
 * @since : 2025/11/28 - 14:38
 */
@EqualsAndHashCode(callSuper = true)
@TableName(value ="epic_free_game_info")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class EpicFreeGameInfo extends BaseEntity {
    private String id;
    private String title;
    private String cover;
    private Integer originalPrice;
    private String originalPriceDesc;
    private String description;
    private String seller;
    private Boolean isFreeNow;
    @JsonFormat(pattern = "yyyy/MM/dd HH:mm:ss", timezone = "Asia/Shanghai")
    private Date freeStart;
    private Long freeStartAt;
    @JsonFormat(pattern = "yyyy/MM/dd HH:mm:ss", timezone = "Asia/Shanghai")
    private Date freeEnd;
    private Long freeEndAt;
    private String link;
}
