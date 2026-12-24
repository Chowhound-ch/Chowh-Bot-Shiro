package per.chowh.bot.plugins.api.service;

import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import per.chowh.bot.plugins.api.domain.EpicFreeGameInfo;
import per.chowh.bot.plugins.api.mapper.EpicFreeGameInfoMapper;
import org.springframework.stereotype.Service;

import java.util.List;

/**
* @author hh825
* @description 针对表【epic_free_game_info(Epic 免费游戏信息)】的数据库操作Service实现
* @createDate 2026-12-24 09:13:59
*/
@Service
public class EpicFreeGameInfoService extends ServiceImpl<EpicFreeGameInfoMapper, EpicFreeGameInfo> {

    public int saveNewGames(List<EpicFreeGameInfo> games) {
        List<EpicFreeGameInfo> validGames = games.stream()
                .filter(game -> game != null && game.getId() != null && !game.getId().isBlank())
                .toList();
        return validGames.isEmpty() ? 0 : baseMapper.insertIfAbsent(validGames);
    }
}




