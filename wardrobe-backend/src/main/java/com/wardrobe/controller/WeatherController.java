package com.wardrobe.controller;

import cn.hutool.http.HttpUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.wardrobe.common.Result;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;

import java.util.*;

/**
 * 天气控制器
 * 全部使用高德地图API（逆地理编码 + 天气查询）
 * 不再依赖和风天气
 */
@RestController
@RequestMapping("/api/weather")
public class WeatherController {

    private static final Logger log = LoggerFactory.getLogger(WeatherController.class);

    @Value("${amap.api-key}")
    private String amapApiKey;

    @Value("${amap.api-url}")
    private String amapApiUrl;

    // 常用城市 → 高德adcode
    private static final Map<String, String> CITY_ADCODE = new HashMap<>();
    static {
        CITY_ADCODE.put("北京", "110000");
        CITY_ADCODE.put("上海", "310000");
        CITY_ADCODE.put("广州", "440100");
        CITY_ADCODE.put("深圳", "440300");
        CITY_ADCODE.put("杭州", "330100");
        CITY_ADCODE.put("成都", "510100");
        CITY_ADCODE.put("武汉", "420100");
        CITY_ADCODE.put("南京", "320100");
        CITY_ADCODE.put("重庆", "500000");
        CITY_ADCODE.put("天津", "120000");
        CITY_ADCODE.put("西安", "610100");
        CITY_ADCODE.put("长沙", "430100");
        CITY_ADCODE.put("郑州", "410100");
        CITY_ADCODE.put("济南", "370100");
        CITY_ADCODE.put("青岛", "370200");
        CITY_ADCODE.put("大连", "210200");
        CITY_ADCODE.put("厦门", "350200");
        CITY_ADCODE.put("昆明", "530100");
        CITY_ADCODE.put("合肥", "340100");
        CITY_ADCODE.put("福州", "350100");
        CITY_ADCODE.put("哈尔滨", "230100");
        CITY_ADCODE.put("沈阳", "210100");
        CITY_ADCODE.put("长春", "220100");
        CITY_ADCODE.put("石家庄", "130100");
        CITY_ADCODE.put("太原", "140100");
        CITY_ADCODE.put("贵阳", "520100");
        CITY_ADCODE.put("南昌", "360100");
        CITY_ADCODE.put("南宁", "450100");
        CITY_ADCODE.put("海口", "460100");
        CITY_ADCODE.put("兰州", "620100");
    }

    /**
     * 获取当前天气（按城市名）
     * 使用高德天气API
     */
    @GetMapping("/current")
    public Result getCurrentWeather(@RequestParam(defaultValue = "北京") String city) {
        // 从内置表查adcode
        String adcode = CITY_ADCODE.get(city);
        if (adcode != null) {
            Map<String, Object> weather = fetchAmapWeather(adcode, city);
            if (weather != null) {
                return Result.success(weather);
            }
        }
        // 尝试直接用城市名查（高德也支持）
        Map<String, Object> weather = fetchAmapWeather(city, city);
        if (weather != null) {
            return Result.success(weather);
        }
        return Result.success(getMockWeather(city));
    }

    /**
     * 获取天气预报
     * 使用高德天气API（extensions=all）
     */
    @GetMapping("/forecast")
    public Result getWeatherForecast(@RequestParam(defaultValue = "北京") String city) {
        String adcode = CITY_ADCODE.getOrDefault(city, city);
        List<Map<String, Object>> forecast = fetchAmapForecast(adcode);
        if (forecast != null && !forecast.isEmpty()) {
            return Result.success(forecast);
        }
        return Result.success(getMockForecast());
    }

    /**
     * 根据GPS经纬度获取天气
     * 流程：高德逆地理编码获取城市+adcode → 高德天气API
     */
    @GetMapping("/location")
    public Result getWeatherByLocation(
            @RequestParam Double longitude,
            @RequestParam Double latitude) {

        // 1. 高德逆地理编码（获取城市名 + adcode）
        Map<String, String> locationInfo = reverseGeocode(longitude, latitude);
        String city = locationInfo.get("city");
        String adcode = locationInfo.get("adcode");
        log.info("GPS定位结果: city={}, adcode={}, 坐标={},{}", city, adcode, longitude, latitude);

        // 2. 用adcode查高德天气
        if (adcode != null && !adcode.isEmpty()) {
            Map<String, Object> weather = fetchAmapWeather(adcode, city);
            if (weather != null) {
                return Result.success(weather);
            }
        }

        // 3. 降级用城市名查
        Map<String, Object> weather = fetchAmapWeather(city, city);
        if (weather != null) {
            return Result.success(weather);
        }

        return Result.success(getMockWeather(city));
    }

    // ==================== 高德天气API ====================

    /**
     * 高德天气 - 实况天气
     * API: https://restapi.amap.com/v3/weather/weatherInfo?key=xxx&city=adcode&extensions=base
     */
    private Map<String, Object> fetchAmapWeather(String cityOrAdcode, String displayCity) {
        try {
            String url = String.format("%s/v3/weather/weatherInfo?key=%s&city=%s&extensions=base",
                    amapApiUrl, amapApiKey, cityOrAdcode);
            log.info("高德天气查询: city={}, adcode={}", displayCity, cityOrAdcode);
            String body = HttpUtil.get(url, 10000);

            if (body == null || !body.trim().startsWith("{")) {
                log.warn("高德天气返回非JSON: {}", body);
                return null;
            }

            JSONObject json = JSON.parseObject(body);
            if ("1".equals(json.getString("status"))) {
                JSONArray lives = json.getJSONArray("lives");
                if (lives != null && !lives.isEmpty()) {
                    JSONObject live = lives.getJSONObject(0);
                    Map<String, Object> weather = new HashMap<>();
                    weather.put("city", displayCity);
                    weather.put("temp", parseIntSafe(live.getString("temperature")));
                    weather.put("text", live.getString("weather"));
                    weather.put("humidity", parseIntSafe(live.getString("humidity")));
                    weather.put("windDir", live.getString("winddirection"));
                    weather.put("windScale", live.getString("windpower"));
                    // 高德没有体感温度，用实际温度近似
                    weather.put("feelsLike", parseIntSafe(live.getString("temperature")));
                    weather.put("province", live.getString("province"));

                    log.info("高德天气成功: city={}, temp={}°C, weather={}",
                            displayCity, live.getString("temperature"), live.getString("weather"));
                    return weather;
                }
            } else {
                log.warn("高德天气返回失败: info={}", json.getString("info"));
            }
        } catch (Exception e) {
            log.error("高德天气查询异常", e);
        }
        return null;
    }

    /**
     * 高德天气 - 预报天气（未来几天）
     * API: https://restapi.amap.com/v3/weather/weatherInfo?key=xxx&city=adcode&extensions=all
     */
    private List<Map<String, Object>> fetchAmapForecast(String cityOrAdcode) {
        try {
            String url = String.format("%s/v3/weather/weatherInfo?key=%s&city=%s&extensions=all",
                    amapApiUrl, amapApiKey, cityOrAdcode);
            String body = HttpUtil.get(url, 10000);

            if (body == null || !body.trim().startsWith("{")) return null;

            JSONObject json = JSON.parseObject(body);
            if ("1".equals(json.getString("status"))) {
                JSONArray forecasts = json.getJSONArray("forecasts");
                if (forecasts != null && !forecasts.isEmpty()) {
                    JSONArray casts = forecasts.getJSONObject(0).getJSONArray("casts");
                    if (casts != null) {
                        List<Map<String, Object>> result = new ArrayList<>();
                        String[] dayLabels = {"今天", "明天", "后天", "大后天"};
                        for (int i = 0; i < casts.size() && i < 4; i++) {
                            JSONObject cast = casts.getJSONObject(i);
                            Map<String, Object> dayMap = new HashMap<>();
                            dayMap.put("date", dayLabels[i]);
                            dayMap.put("weather", cast.getString("dayweather"));
                            dayMap.put("icon", getWeatherEmoji(cast.getString("dayweather")));
                            dayMap.put("tempMin", parseIntSafe(cast.getString("nighttemp")));
                            dayMap.put("tempMax", parseIntSafe(cast.getString("daytemp")));
                            result.add(dayMap);
                        }
                        return result;
                    }
                }
            }
        } catch (Exception e) {
            log.error("高德预报查询失败", e);
        }
        return null;
    }

    // ==================== 高德逆地理编码 ====================

    /**
     * 返回 city 和 adcode
     */
    private Map<String, String> reverseGeocode(double longitude, double latitude) {
        Map<String, String> result = new HashMap<>();
        result.put("city", "北京");
        result.put("adcode", "110000");

        try {
            String url = String.format("%s/v3/geocode/regeo?key=%s&location=%.6f,%.6f&output=JSON",
                    amapApiUrl, amapApiKey, longitude, latitude);
            String body = HttpUtil.get(url, 10000);
            JSONObject json = JSON.parseObject(body);
            if ("1".equals(json.getString("status"))) {
                JSONObject regeocode = json.getJSONObject("regeocode");
                if (regeocode != null) {
                    JSONObject addr = regeocode.getJSONObject("addressComponent");
                    if (addr != null) {
                        // 获取adcode
                        String adcode = addr.getString("adcode");
                        if (adcode != null && adcode.length() >= 4) {
                            // 取前4位 + "00" 变成市级adcode
                            result.put("adcode", adcode.substring(0, 4) + "00");
                        }

                        // 获取城市名
                        String city = addr.getString("city");
                        if (city == null || city.isEmpty() || "[]".equals(city)) {
                            city = addr.getString("province");
                        }
                        if (city != null && city.endsWith("市")) {
                            city = city.substring(0, city.length() - 1);
                        }
                        if (city != null && !city.isEmpty()) {
                            result.put("city", city);
                        }
                    }
                }
            }
        } catch (Exception e) {
            log.error("高德逆地理编码失败", e);
        }
        return result;
    }

    // ==================== 辅助方法 ====================

    private int parseIntSafe(String s) {
        try { return s != null ? Integer.parseInt(s) : 0; }
        catch (Exception e) { return 0; }
    }

    private String getWeatherEmoji(String weather) {
        if (weather == null) return "🌤️";
        if (weather.contains("晴")) return "☀️";
        if (weather.contains("云")) return "⛅";
        if (weather.contains("阴")) return "☁️";
        if (weather.contains("雨")) return "🌧️";
        if (weather.contains("雪")) return "🌨️";
        if (weather.contains("雷")) return "⛈️";
        return "🌤️";
    }

    private Map<String, Object> getMockWeather(String city) {
        Map<String, Object> w = new HashMap<>();
        w.put("city", city);
        w.put("temp", 22);
        w.put("text", "多云");
        w.put("humidity", 60);
        w.put("windDir", "东南");
        w.put("windScale", "3");
        w.put("feelsLike", 21);
        return w;
    }

    private List<Map<String, Object>> getMockForecast() {
        List<Map<String, Object>> list = new ArrayList<>();
        String[][] data = {{"今天", "☀️", "18", "26"}, {"明天", "⛅", "16", "24"}, {"后天", "🌧️", "14", "20"}};
        for (String[] d : data) {
            Map<String, Object> m = new HashMap<>();
            m.put("date", d[0]); m.put("icon", d[1]); m.put("tempMin", Integer.parseInt(d[2])); m.put("tempMax", Integer.parseInt(d[3]));
            list.add(m);
        }
        return list;
    }
}
