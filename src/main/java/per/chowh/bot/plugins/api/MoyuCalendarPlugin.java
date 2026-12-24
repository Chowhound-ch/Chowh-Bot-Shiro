package per.chowh.bot.plugins.api;

import cn.hutool.core.util.StrUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import per.chowh.bot.core.bot.domain.ChowhBot;
import per.chowh.bot.core.event.message.GroupMessageEvent;
import per.chowh.bot.core.registery.annotation.EventListener;
import per.chowh.bot.core.utils.MsgBuilder;
import per.chowh.bot.ext.distribute.MsgDistributeService;
import per.chowh.bot.utils.HttpUtils;
import tools.jackson.databind.JsonNode;

import java.io.IOException;

/**
 * 摸鱼人日历
 * @author Chowhound
 */
@Component
@RequiredArgsConstructor
public class MoyuCalendarPlugin {
    public static final String MOYU = "moyu";
    private static final String MOYU_CALENDAR_API = "https://api.moyujidi.com/api/moyurili";

    private final MsgDistributeService distributeService;

    @Scheduled(cron = "0 30 8 * * ?")
    public void pushMoyuCalendar() throws IOException {
        String message = getMoyuCalendarMsg();
        if (!message.isEmpty()) {
            distributeService.distributeMsg(message, MOYU);
        }
    }

    @EventListener(cmd = "摸鱼", name = "摸鱼人日历")
    public void getMoyuCalendar(ChowhBot bot, GroupMessageEvent event) throws IOException {
        String message = getMoyuCalendarMsg();
        bot.sendGroupMsg(event.getGroupId(), message.isEmpty() ? "摸鱼人日历获取失败" : message, false);
    }

    private String getMoyuCalendarMsg() throws IOException {
        JsonNode data = HttpUtils.doGetJson(MOYU_CALENDAR_API);
        if (data == null || data.path("code").asInt(-1) != 0) {
            return "";
        }
        String imageUrl = data.get("data").get("url").asString("");
        if (StrUtil.isBlank(imageUrl)) {
            return "";
        }
        byte[] bytes = HttpUtils.doGetBytes(imageUrl);

        return bytes.length == 0 ? "" : MsgBuilder.builder().img(bytes).build();
    }
}
