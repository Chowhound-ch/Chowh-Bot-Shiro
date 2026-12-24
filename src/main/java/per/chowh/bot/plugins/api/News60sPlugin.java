package per.chowh.bot.plugins.api;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import per.chowh.bot.common.constants.Constants;
import per.chowh.bot.core.bot.domain.ChowhBot;
import per.chowh.bot.core.event.message.GroupMessageEvent;
import per.chowh.bot.core.registery.annotation.EventListener;
import per.chowh.bot.core.utils.MsgBuilder;
import per.chowh.bot.ext.distribute.MsgDistributeService;
import per.chowh.bot.utils.HttpProxyUtils;
import tools.jackson.databind.JsonNode;

import java.io.IOException;

/**
 * 60s 读懂世界
 * @author Chowhound
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class News60sPlugin {
    public static final String NEWS = "60s";

    private final MsgDistributeService distributeService;

    @Scheduled(cron = "0 30 8 * * ?")
    public void pushNews() throws IOException {
        distributeService.distributeMsg(getNewsMsg(), NEWS);
    }

    @EventListener(cmd = NEWS, name = "60s读懂世界")
    public void getNews(ChowhBot bot, GroupMessageEvent event) throws IOException {
        bot.sendGroupMsg(event.getGroupId(), getNewsMsg(), false);
    }

    private String getNewsMsg() throws IOException {
        JsonNode node = HttpProxyUtils.doGetJson(Constants.getVikiUrl() + "/v2/60s");
        byte[] bytes = null;
        if (node != null && !node.isEmpty()) {
            int code = node.get("code").intValue();
            if (code == 200) {
                String url = node.get("data").get("image").asString();
                try {
                    bytes = HttpProxyUtils.doGetBytes(url);
                } catch (Exception e) {
                    log.error("60s读懂世界图片获取失败，使用文字版本", e);
                    return node.get("data").asString();
                }
            }
        }
        if (bytes == null || bytes.length == 0) {
            return "获取失败";
        }
        return new MsgBuilder()
                .img(bytes)
                .build();
    }
}
