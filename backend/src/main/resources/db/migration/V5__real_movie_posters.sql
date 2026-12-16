-- 将 16 部影片的展示海报切换为本地真实电影封面 JPG。
-- 海报文件位于 frontend/public/posters/，来源与版权说明见 docs/POSTERS.md。

UPDATE movies
SET poster_url = CASE id
    WHEN 1 THEN '/posters/the-wandering-earth-2.jpg'
    WHEN 2 THEN '/posters/the-shawshank-redemption.jpg'
    WHEN 3 THEN '/posters/interstellar.jpg'
    WHEN 4 THEN '/posters/oppenheimer.jpg'
    WHEN 5 THEN '/posters/ne-zha-2.jpg'
    WHEN 6 THEN '/posters/yolo.jpg'
    WHEN 7 THEN '/posters/creation-of-the-gods.jpg'
    WHEN 8 THEN '/posters/lost-in-the-stars.jpg'
    WHEN 9 THEN '/posters/the-wandering-earth.jpg'
    WHEN 10 THEN '/posters/full-river-red.jpg'
    WHEN 11 THEN '/posters/no-more-bets.jpg'
    WHEN 12 THEN '/posters/chang-an.jpg'
    WHEN 13 THEN '/posters/lighting-up-the-stars.jpg'
    WHEN 14 THEN '/posters/sheep-without-a-shepherd.jpg'
    WHEN 15 THEN '/posters/article-20.jpg'
    WHEN 16 THEN '/posters/love-myth.jpg'
    ELSE poster_url
END
WHERE id BETWEEN 1 AND 16;
