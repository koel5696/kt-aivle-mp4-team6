import { useState } from 'react';
import { generateCoverImage } from '../api/openai.js';
import { useToast } from '../../../shared/contexts/ToastContext.js';

// AI 표지 생성 상태와 실행 로직
// onGenerated(dataUrl): 생성된 표지 처리. 실패하면 throw → error에 안내 문구
export default function useCoverGenerator({
  title,
  author,
  content,
  onGenerated,
  onBusyChange,
  successMessage,
}) {
  const toast = useToast();
  const [apiKey, setApiKey] = useState('');
  const [quality, setQuality] = useState('low');
  const [isGenerating, setIsGenerating] = useState(false);
  const [error, setError] = useState(null);

  function setBusy(busy) {
    setIsGenerating(busy);
    onBusyChange?.(busy);
  }

  function changeApiKey(value) {
    setApiKey(value);
    if (error) setError(null);
  }

  async function generate() {
    const key = apiKey.trim();
    if (!key) {
      setError('API 키를 입력해 주세요.');
      return;
    }
    if (!title.trim() || !author.trim() || !content.trim()) {
      setError('제목, 저자, 내용을 먼저 입력해 주세요.');
      return;
    }

    setBusy(true);
    setError(null);
    try {
      const data = await generateCoverImage({
        apiKey: key,
        quality,
        title: title.trim(),
        author: author.trim(),
        content: content.trim(),
      });
      await onGenerated(data.imageUrl);
      setApiKey('');
      toast.success(`${successMessage} (비용: 약 $${data.cost.toFixed(4)})`);
    } catch (err) {
      // 실패하면 입력한 키는 그대로 두어 바로 고칠 수 있게 함
      setError(err.message);
    } finally {
      setBusy(false);
    }
  }

  return {
    apiKey,
    changeApiKey,
    quality,
    setQuality,
    isGenerating,
    error,
    generate,
  };
}
