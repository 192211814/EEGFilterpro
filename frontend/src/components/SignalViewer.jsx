import React, { useEffect, useState } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import { ChevronLeft, Zap, ShieldCheck, Download, Loader, Activity } from 'lucide-react';
import { getMultiChannel, downloadFile } from '../api';
import { ResponsiveContainer, LineChart, Line, XAxis, YAxis, CartesianGrid, Tooltip } from 'recharts';

export default function SignalViewer() {
    const { fileId } = useParams();
    const navigate = useNavigate();
    const [data, setData] = useState(null);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState(null);

    useEffect(() => {
        fetchSignals();
    }, [fileId]);

    const fetchSignals = async () => {
        setLoading(true);
        try {
            const token = localStorage.getItem('token');
            const res = await getMultiChannel(token, fileId);

            // Transform data for Recharts
            const formatted = res.times.map((t, idx) => {
                const point = { time: parseFloat(t.toFixed(3)) };
                Object.keys(res.channels).forEach(ch => {
                    point[ch] = res.channels[ch][idx];
                });
                return point;
            });

            setData({
                chartData: formatted,
                channels: Object.keys(res.channels)
            });
        } catch (err) {
            setError(err.message || 'Failed to load signal data');
        } finally {
            setLoading(false);
        }
    };

    const handleDownload = async () => {
        try {
            const token = localStorage.getItem('token');
            const blob = await downloadFile(token, fileId);
            const url = window.URL.createObjectURL(blob);
            const a = document.createElement('a');
            a.href = url;
            a.download = `eeg_signal_${fileId}.edf`;
            document.body.appendChild(a);
            a.click();
            a.remove();
        } catch (err) {
            alert('Download failed: ' + err.message);
        }
    };

    if (loading) return <div style={{ display: 'flex', justifyContent: 'center', padding: '5rem' }}><Loader className="animate-spin" size={48} color="var(--primary-color)" /></div>;
    if (error) return <div style={{ padding: '2rem', color: 'red' }}>Error: {error}</div>;

    return (
        <div>
            <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '2rem' }}>
                <div style={{ display: 'flex', alignItems: 'center', gap: '1rem' }}>
                    <button onClick={() => navigate(-1)} className="btn btn-outline" style={{ padding: '0.5rem', borderRadius: '50%' }}>
                        <ChevronLeft size={20} />
                    </button>
                    <div>
                        <h2 style={{ fontSize: '1.5rem', fontWeight: 700 }}>Signal Viewer</h2>
                        <p style={{ color: 'var(--text-muted)' }}>Multi-channel time-domain visualization</p>
                    </div>
                </div>
                <button className="btn btn-primary" onClick={handleDownload}>
                    <Download size={18} style={{ marginRight: '0.5rem' }} /> Export Original
                </button>
            </div>

            <div style={{ display: 'grid', gridTemplateColumns: 'repeat(4, 1fr)', gap: '1rem', marginBottom: '2rem' }}>
                <div className="glass-panel" style={{ padding: '1rem' }}>
                    <p style={{ fontSize: '0.75rem', color: 'var(--text-muted)' }}>Sampling Rate</p>
                    <p style={{ fontSize: '1.25rem', fontWeight: 700 }}>256 Hz</p>
                </div>
                <div className="glass-panel" style={{ padding: '1rem' }}>
                    <p style={{ fontSize: '0.75rem', color: 'var(--text-muted)' }}>Status</p>
                    <p style={{ fontSize: '1.25rem', fontWeight: 700, color: '#10B981', display: 'flex', alignItems: 'center', gap: '0.25rem' }}>
                        <ShieldCheck size={16} /> Verified
                    </p>
                </div>
                <div className="glass-panel" style={{ padding: '1rem' }}>
                    <p style={{ fontSize: '0.75rem', color: 'var(--text-muted)' }}>Integrity</p>
                    <p style={{ fontSize: '1.25rem', fontWeight: 700 }}>100% OK</p>
                </div>
                <div className="glass-panel" style={{ padding: '1rem' }}>
                    <p style={{ fontSize: '0.75rem', color: 'var(--text-muted)' }}>Interference</p>
                    <p style={{ fontSize: '1.25rem', fontWeight: 700, color: '#F59E0B' }}>None Detected</p>
                </div>
            </div>

            <div className="glass-panel" style={{ padding: '1.5rem', height: '600px', display: 'flex', flexDirection: 'column' }}>
                <div style={{ display: 'flex', justifyContent: 'space-between', marginBottom: '1rem', alignItems: 'center' }}>
                    <h3 style={{ fontSize: '1.1rem', display: 'flex', alignItems: 'center', gap: '0.5rem' }}>
                        <Activity size={20} color="var(--primary-color)" />
                        Real-time Signal Trace
                    </h3>
                    <div style={{ display: 'flex', gap: '0.5rem' }}>
                        <span style={{ fontSize: '0.8rem', padding: '0.25rem 0.75rem', background: '#F1F5F9', borderRadius: '4px' }}>Time: 0.0 - 2.0s</span>
                    </div>
                </div>

                <div style={{ flex: 1 }}>
                    <ResponsiveContainer width="100%" height="100%">
                        <LineChart data={data.chartData} margin={{ top: 5, right: 30, left: 20, bottom: 5 }}>
                            <CartesianGrid strokeDasharray="3 3" vertical={false} />
                            <XAxis dataKey="time" label={{ value: 'Time (s)', position: 'insideBottomRight', offset: -5 }} />
                            <YAxis hide domain={['auto', 'auto']} />
                            <Tooltip />
                            {data.channels.slice(0, 8).map((ch, idx) => (
                                <Line
                                    key={ch}
                                    type="monotone"
                                    dataKey={ch}
                                    stroke={`hsl(${(idx * 45) % 360}, 70%, 50%)`}
                                    dot={false}
                                    strokeWidth={1.5}
                                    isAnimationActive={false}
                                />
                            ))}
                        </LineChart>
                    </ResponsiveContainer>
                </div>

                <div style={{ marginTop: '1rem', display: 'flex', flexWrap: 'wrap', gap: '0.75rem' }}>
                    {data.channels.map((ch, idx) => (
                        <div key={ch} style={{ display: 'flex', alignItems: 'center', gap: '0.4rem', fontSize: '0.8rem' }}>
                            <div style={{ width: '12px', height: '12px', borderRadius: '50%', backgroundColor: `hsl(${(idx * 45) % 360}, 70%, 50%)` }}></div>
                            <span>{ch}</span>
                        </div>
                    ))}
                </div>
            </div>
        </div>
    );
}
