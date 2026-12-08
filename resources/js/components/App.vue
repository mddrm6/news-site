<template>
    <div v-if="article != null" class="push-notification">
        <div class="push-content">
            <strong>Новая статья!</strong>
            <p>
                Добавлена новость: 
                <a :href="`/articles/${article.id}`">{{ article.name }}</a>
            </p>
            <button @click="article = null" class="push-close">✖</button>
        </div>
    </div>
</template>

<script>
import Echo from 'laravel-echo';
import Pusher from 'pusher-js';

window.Pusher = Pusher;

export default {
    data() {
        return { article: null };
    },
    created() {
        window.Echo = new Echo({
            broadcaster: 'pusher',
            key: import.meta.env.VITE_PUSHER_APP_KEY,
            cluster: import.meta.env.VITE_PUSHER_APP_CLUSTER,
            forceTLS: true,
            namespace: false
        });

        window.Echo.channel('test')
            .listen('NewArticleEvent', (data) => {
                console.log('Получено уведомление:', data);
                this.article = data; 
                
                setTimeout(() => { this.article = null; }, 10000);
            });
    }
}
</script>

<style>
.push-notification {
    position: fixed;
    top: 20px;
    right: 20px;
    z-index: 9999;
    background: #3498db;
    color: white;
    padding: 1.5rem;
    border-radius: 8px;
    box-shadow: 0 4px 12px rgba(0,0,0,0.2);
    max-width: 350px;
    animation: slideIn 0.3s ease-out;
}
.push-notification a { color: #f1c40f; text-decoration: underline; }
.push-close {
    position: absolute;
    top: 5px;
    right: 10px;
    background: none;
    border: none;
    color: white;
    cursor: pointer;
    font-size: 1.2rem;
}
@keyframes slideIn {
    from { transform: translateX(100%); opacity: 0; }
    to { transform: translateX(0); opacity: 1; }
}
</style>