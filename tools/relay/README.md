# Melodia 自建中继

在同一局域网中打开两端的跨设备联动并配对一次。中继只接受已配对设备的连接流程，不能代替首次配对。令牌保存在应用私有偏好文件中，请使用专用随机值，避免与账号密码共用。

在可从两端访问的主机上使用 Python 3.11 及以上版本运行。准备指向主机的域名、匹配域名的有效证书链和私钥。允许客户端访问 TCP 9443。中继使用原始 TLS，不能挂在普通 HTTP 反向代理路径下。

    export MELODIA_CERT=/path/to/fullchain.pem
    export MELODIA_KEY=/path/to/privkey.pem
    export MELODIA_TOKEN="$(python3 -c 'import secrets; print(secrets.token_urlsafe(32))')"
    python3 relay.py

将令牌安全保存，以便重启服务时沿用。可选环境变量为 MELODIA_BIND 和 MELODIA_PORT。在 Windows 和 Android 的网络设置中启用联动，点“自定义 TLS 中继”，分别填同一域名、端口和令牌。安卓系统和 Windows 随附 Java 运行时都要信任证书。电脑需保持运行。手机切换移动网络后在已配对列表选择电脑，或等待自动重连。优先直连，失败后尝试中继。两端都点“停用并清除”即可恢复仅局域网模式。

中继能看到 IP、设备名称、设备标识、连接时长和流量大小。中继不解密应用已经加密的会话数据，不提供音乐源、文件代理或内网穿透。跨网后仅局域网可见的媒体地址仍可能不可达。建议限个人使用，以低权限账户运行并限制证书和环境文件的读取权限。证书更新后重启服务。
