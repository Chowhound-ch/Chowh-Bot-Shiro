package per.chowh.bot.plugins.api;

import cn.hutool.core.date.DateUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import okhttp3.MediaType;
import okhttp3.Response;
import okhttp3.ResponseBody;
import org.springframework.dao.DataAccessException;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import per.chowh.bot.common.constants.Constants;
import per.chowh.bot.core.bot.domain.ChowhBot;
import per.chowh.bot.core.event.message.GroupMessageEvent;
import per.chowh.bot.core.registery.annotation.EventListener;
import per.chowh.bot.core.utils.MsgBuilder;
import per.chowh.bot.ext.distribute.MsgDistributeService;
import per.chowh.bot.plugins.api.domain.EpicFreeGameInfo;
import per.chowh.bot.plugins.api.service.EpicFreeGameInfoService;
import per.chowh.bot.utils.DateUtils;
import per.chowh.bot.utils.FreeMarkerUtils;
import per.chowh.bot.utils.HttpUtils;
import per.chowh.bot.utils.JacksonUtil;
import per.chowh.bot.utils.PlaywrightScreenshot;
import tools.jackson.databind.JsonNode;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

/**
 * Epic 周免
 * @author Chowhound
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class EpicFreeGamePlugin {
    public static final String EPIC_FREE = "epic";

    private final MsgDistributeService distributeService;
    private final EpicFreeGameInfoService epicFreeGameInfoService;

    @Scheduled(cron = "0 0 10 * * ?")
    public void pushEpicWeekFree() throws IOException {
        String message = getEpicWeekFreeMsg(true);
        if (!message.isEmpty()) {
            distributeService.distributeMsg(message, EPIC_FREE);
        }
    }

    @EventListener(cmd = EPIC_FREE, name = "epic周免")
    public void getEpicWeekFree(ChowhBot bot, GroupMessageEvent event) throws IOException {
        String message = getEpicWeekFreeMsg(false);
        bot.sendGroupMsg(event.getGroupId(), message.isEmpty() ? "查询失败" : message, false);
    }

    private String getEpicWeekFreeMsg(boolean requireStartToday) throws IOException {
        JsonNode node = HttpUtils.doGetJson(Constants.getVikiUrl() + "/v2/epic");
        if (node == null || node.path("code").asInt(0) != 200 || !node.path("data").isArray()) {
            return "";
        }
        List<EpicFreeGameInfo> games = JacksonUtil.readListValue(node.get("data"), EpicFreeGameInfo.class);
        if (games == null) {
            return "";
        }

        try {
            epicFreeGameInfoService.saveNewGames(games);
        } catch (DataAccessException e) {
            log.warn("Epic 周免游戏入库失败", e);
        }

        Date now = new Date();
        if (requireStartToday && games.stream().noneMatch(game -> game != null
                && game.getFreeStart() != null && DateUtil.isSameDay(game.getFreeStart(), now))) {
            return "";
        }

        List<Map<String, String>> current = new ArrayList<>();
        List<Map<String, String>> upcoming = new ArrayList<>();
        for (EpicFreeGameInfo game : games) {
            if (game == null || (game.getFreeEnd() != null && !now.before(game.getFreeEnd()))) {
                continue;
            }
            boolean isUpcoming = game.getFreeStart() != null
                    ? now.before(game.getFreeStart()) : !Boolean.TRUE.equals(game.getIsFreeNow());
            Map<String, String> card = Map.of(
                    "title", game.getTitle() == null ? "未命名游戏" : game.getTitle(),
                    "cover", loadEpicCover(game.getCover()),
                    "price", game.getOriginalPriceDesc() == null ? "" : game.getOriginalPriceDesc(),
                    "seller", game.getSeller() == null ? "" : game.getSeller(),
                    "description", game.getDescription() == null ? "" : game.getDescription(),
                    "start", game.getFreeStart() == null ? "待公布" : DateUtils.formatCN(game.getFreeStart()),
                    "end", game.getFreeEnd() == null ? "待公布" : DateUtils.formatCN(game.getFreeEnd()),
                    "link", game.getLink() == null ? "" : game.getLink());
            (isUpcoming ? upcoming : current).add(card);
        }

        String html = FreeMarkerUtils.getTemplate("msg/epic_week_free.ftl",
                Map.of("current", current, "upcoming", upcoming));
        if (html.isBlank()) {
            throw new IllegalStateException("Epic 周免模板渲染失败");
        }
        byte[] image = PlaywrightScreenshot.takeHtmlScreenshot(html, ".epic-report");
        MsgBuilder builder = new MsgBuilder();
        builder.img(image);
        Stream.concat(current.stream(), upcoming.stream())
                .filter(card -> !card.get("link").isBlank())
                .forEach(card -> builder.text("\n" + card.get("title") + "\n" + card.get("link")));
        return builder.build();
    }

    private String loadEpicCover(String url) {
        if (url == null || url.isBlank()) {
            return "";
        }
        try (Response response = HttpUtils.doGet(null, url, null)) {
            ResponseBody body = response.body();
            MediaType type = body.contentType();
            if (!response.isSuccessful() || type == null || !"image".equals(type.type())) {
                return "";
            }
            byte[] bytes = body.byteStream().readAllBytes();
            if (bytes.length > 0) {
                return "data:image/" + type.subtype() + ";base64," + Base64.getEncoder().encodeToString(bytes);
            }
        } catch (IOException | IllegalArgumentException e) {
            log.warn("Epic 游戏封面获取失败：{}", e.getMessage());
        }
        return "";
    }
}
