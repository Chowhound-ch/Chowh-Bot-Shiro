package per.chowh.bot.plugins.api.mapper;

import per.chowh.bot.plugins.api.domain.EpicFreeGameInfo;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
* @author hh825
* @description 针对表【epic_free_game_info(Epic 免费游戏信息)】的数据库操作Mapper
* @createDate 2026-12-24 09:13:59
* @Entity per.chowh.bot.plugins.api.domain.EpicFreeGameInfo
*/
public interface EpicFreeGameInfoMapper extends BaseMapper<EpicFreeGameInfo> {

    int insertIfAbsent(@Param("games") List<EpicFreeGameInfo> games);
}




