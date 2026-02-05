-- Fixed window rate limiter (atomic)
-- KEYS[1]: redis key, e.g. "ratelimit:clientId"
-- ARGV[1]: limit (max requests per window)
-- ARGV[2]: window size in milliseconds
-- ARGV[3]: current time in milliseconds
-- Returns: 1 = allowed, 0 = rejected

local key = KEYS[1]
local limit = tonumber(ARGV[1])
local window_ms = tonumber(ARGV[2])
local now = tonumber(ARGV[3])

local current = redis.call("GET", key)
local count
local window_end

if current == false or current == nil or current == "" then
  count = 1
  window_end = now + window_ms
else
  local sep = string.find(current, ":")
  if sep == nil then
    count = 1
    window_end = now + window_ms
  else
    count = tonumber(string.sub(current, 1, sep - 1))
    window_end = tonumber(string.sub(current, sep + 1, -1))
    if now >= window_end then
      count = 1
      window_end = now + window_ms
    else
      count = count + 1
    end
  end
end

local value = tostring(count) .. ":" .. tostring(window_end)
redis.call("SET", key, value)
redis.call("PEXPIRE", key, window_ms + 1000)

if count > limit then
  return 0
else
  return 1
end
