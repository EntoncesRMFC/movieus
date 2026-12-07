async function uploadFile(input, type, targetId) {
    const file = input.files[0];
    if (!file) return;
    const target = document.getElementById(targetId);
    const progress = type === 'videos' ? document.getElementById('videoProgress') : null;
    const body = new FormData();
    body.append('file', file);
    body.append('type', type);
    if (progress) progress.style.display = 'block';
    target.value = '⏳ 上传中...';
    try {
        const response = await fetch('/admin/upload', {method: 'POST', body});
        const result = await response.json();
        if (!response.ok || !result.url) throw new Error(result.error || '未知错误');
        target.value = result.url;
        if (type === 'covers') document.getElementById('coverPreview').src = result.url;
    } catch (error) {
        target.value = '';
        alert('上传失败: ' + error.message);
    } finally {
        if (progress) progress.style.display = 'none';
    }
}
