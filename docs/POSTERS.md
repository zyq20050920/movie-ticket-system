# 电影海报资源说明

本项目的 16 张展示海报已从豆瓣电影公开页面/搜索接口获取并下载到本地，页面运行时只读取 `frontend/public/posters/*.jpg`，不依赖外网图片链接。海报为真实电影宣传海报，不再使用自制概念 SVG。

## 本地文件与来源

| 电影 | 年份 | 本地文件 | 来源页面 |
| --- | --- | --- | --- |
| 流浪地球2 | 2023 | `the-wandering-earth-2.jpg` | [豆瓣电影](https://movie.douban.com/subject/35267208/) |
| 肖申克的救赎 | 1994 | `the-shawshank-redemption.jpg` | [豆瓣电影](https://movie.douban.com/subject/1292052/) |
| 星际穿越 | 2014 | `interstellar.jpg` | [豆瓣电影](https://movie.douban.com/subject/1889243/) |
| 奥本海默 | 2023 | `oppenheimer.jpg` | [豆瓣电影](https://movie.douban.com/subject/35593344/) |
| 哪吒之魔童闹海 | 2025 | `ne-zha-2.jpg` | [豆瓣电影](https://movie.douban.com/subject/34780991/) |
| 热辣滚烫 | 2024 | `yolo.jpg` | [豆瓣电影](https://movie.douban.com/subject/36081094/) |
| 封神第一部 | 2023 | `creation-of-the-gods.jpg` | [豆瓣电影](https://movie.douban.com/subject/10604086/) |
| 消失的她 | 2023 | `lost-in-the-stars.jpg` | [豆瓣电影](https://movie.douban.com/subject/35660795/) |
| 流浪地球 | 2019 | `the-wandering-earth.jpg` | [豆瓣电影](https://movie.douban.com/subject/26266893/) |
| 满江红 | 2023 | `full-river-red.jpg` | [豆瓣电影](https://movie.douban.com/subject/35766491/) |
| 孤注一掷 | 2023 | `no-more-bets.jpg` | [豆瓣电影](https://movie.douban.com/subject/35267224/) |
| 长安三万里 | 2023 | `chang-an.jpg` | [豆瓣电影](https://movie.douban.com/subject/36035676/) |
| 人生大事 | 2022 | `lighting-up-the-stars.jpg` | [豆瓣电影](https://movie.douban.com/subject/35460157/) |
| 误杀 | 2019 | `sheep-without-a-shepherd.jpg` | [豆瓣电影](https://movie.douban.com/subject/30176393/) |
| 第二十条 | 2024 | `article-20.jpg` | [豆瓣电影](https://movie.douban.com/subject/36208094/) |
| 爱情神话 | 2021 | `love-myth.jpg` | [豆瓣电影](https://movie.douban.com/subject/35376457/) |

所有图片统一为本地 JPG，宽度 800px，海报文件保存在 [frontend/public/posters](../frontend/public/posters)。数据库通过 `movies.poster_url` 指向这些本地路径；`V5__real_movie_posters.sql` 负责把 V4 的概念海报地址更新为真实海报地址。

## 替换方式

- 用同名 JPG 覆盖 `frontend/public/posters/` 下的文件即可替换海报；
- 也可以在管理员“电影管理”中修改海报地址，或直接更新数据库 `movies.poster_url`；
- 页面通过 `PosterImage` 组件统一加载，加载失败时显示占位内容。

## 版权说明

以上海报图片的版权归原电影片方、发行方及相关权利人所有，本项目仅用于课程作业与教学演示的本地离线展示，不用于商业用途。若项目需要公开发布或商业使用，请替换为获得授权的海报素材或取得相应许可。
