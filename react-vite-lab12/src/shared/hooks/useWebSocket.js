import { useEffect, useRef, useState } from 'react';

export function useWebSocket(url, onMessage, enabled = true) {
    const [isConnected, setIsConnected] = useState(false);
    const wsRef = useRef(null);
    const reconnectTimeoutRef = useRef(null);
    const reconnectAttemptsRef = useRef(0);
    const reconnectDelay = 3000; // 3 секунды
    const maxReconnectDelay = 30000; // 30 секунд

    useEffect(() => {
        if (!enabled) {
            return;
        }

        let isUnmounted = false;

        const connect = () => {
            if (isUnmounted) {
                return;
            }
            try {
                // Определяем WebSocket URL в зависимости от окружения
                const wsUrl = url.startsWith('ws://') || url.startsWith('wss://')
                    ? url
                    : `${window.location.protocol === 'https:' ? 'wss:' : 'ws:'}//${window.location.host}${url}`;

                const ws = new WebSocket(wsUrl);
                wsRef.current = ws;

                ws.onopen = () => {
                    console.log('WebSocket connected');
                    setIsConnected(true);
                    reconnectAttemptsRef.current = 0;
                };

                ws.onmessage = (event) => {
                    try {
                        const data = JSON.parse(event.data);
                        if (onMessage) {
                            onMessage(data);
                        }
                    } catch (error) {
                        console.error('Error parsing WebSocket message:', error);
                    }
                };

                ws.onerror = (error) => {
                    console.error('WebSocket error:', error);
                };

                ws.onclose = () => {
                    console.log('WebSocket disconnected');
                    setIsConnected(false);

                    // Бесконечный reconnect с плавным backoff: 3s, 6s, 9s ... до 30s
                    reconnectAttemptsRef.current += 1;
                    const delay = Math.min(
                        reconnectDelay * reconnectAttemptsRef.current,
                        maxReconnectDelay
                    );
                    reconnectTimeoutRef.current = setTimeout(() => {
                        console.log(`Reconnecting... Attempt ${reconnectAttemptsRef.current}`);
                        connect();
                    }, delay);
                };
            } catch (error) {
                console.error('Error creating WebSocket:', error);
            }
        };

        connect();

        return () => {
            isUnmounted = true;
            if (reconnectTimeoutRef.current) {
                clearTimeout(reconnectTimeoutRef.current);
            }
            if (wsRef.current) {
                wsRef.current.close();
                wsRef.current = null;
            }
        };
    }, [url, onMessage, enabled]);

    return {
        isConnected,
        send: (message) => {
            if (wsRef.current && wsRef.current.readyState === WebSocket.OPEN) {
                wsRef.current.send(JSON.stringify(message));
            }
        }
    };
}
