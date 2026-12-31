local stock = redis.call('GET', KEYS[1])
if not stock then return -1 end                        -- 재고 정보 없음
if tonumber(stock) < tonumber(ARGV[1]) then return 0 end  -- 품절
redis.call('DECRBY', KEYS[1], ARGV[1])
return 1                                               -- 성공