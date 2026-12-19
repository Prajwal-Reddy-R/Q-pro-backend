// =============================================================================
// DEVELOPER 3 - STARTER PAGE: Live Queue Dashboard (/queue)
// Replace this stub component with your form, state (useState/useEffect), and display cards.
// Shared CSS classes (.card, .btn, .table, .grid-2, .form-control) are in src/styles/main.css.
// =============================================================================
import { useState, useEffect } from "react";
import { Link, useSearchParams } from "react-router-dom";
import { queueApi } from "../api/queueApi";
import "../dev3.css";

// =============================================================================
// DEVELOPER 3 - LIVE QUEUE DASHBOARD
// =============================================================================


const LiveQueueBoardPage = () => {

    const [searchParams] = useSearchParams();

    const tenantId = Number(searchParams.get("tenantId") || 1);
    const branchId = Number(searchParams.get("branchId") || 1);

    const [queue, setQueue] = useState(null);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState("");
    const [lastUpdated, setLastUpdated] = useState("");

    // Fetch live queue details
    const fetchQueue = async () => {

        try {

            const data = await queueApi.getLiveQueue(
                branchId,
                tenantId
            );

            setQueue(data);
            setError("");

            setLastUpdated(
                new Date().toLocaleTimeString()
            );

        } catch (error) {

            setError(
                error.response?.data?.message ||
                "Unable to fetch live queue details"
            );

        } finally {

            setLoading(false);

        }
    };


    // Automatically refresh every 5 seconds
    useEffect(() => {

        fetchQueue();

        const interval = setInterval(fetchQueue, 5000);

        return () => clearInterval(interval);

    }, [tenantId, branchId]);


    return (

        <div className="dev3-queue-page">

            {/* Page Header */}

            <div className="dev3-queue-header">

                <div>

                    <h1>Live Queue Dashboard</h1>

                    <p>
                        Monitor real-time queue activity
                        and token status.
                    </p>

                </div>

                <button
                    className="btn dev3-refresh-btn"
                    onClick={fetchQueue}
                >
                    Refresh Queue
                </button>

            </div>


            {/* Navigation */}

            <div className="dev3-navigation">

                <Link to={`/booking?tenantId=${tenantId}&branchId=${branchId}`}>
                    Book Token
                </Link>

                <Link to={`/recover?tenantId=${tenantId}&branchId=${branchId}`}>
                    Recover Token
                </Link>

            </div>


            {/* Branch Information */}

            <div className="dev3-queue-info">

                <span>Tenant ID: {tenantId}</span>

                <span>Branch ID: {branchId}</span>

                <span>Auto-refresh: Every 5 seconds</span>

                <span>Last Updated: {lastUpdated || "--"}</span>

            </div>


            {/* Loading Message */}

            {loading && (
                <p className="dev3-loading">
                    Loading queue details...
                </p>
            )}


            {/* Error Message */}

            {error && (
                <div className="dev3-error">
                    {error}
                </div>
            )}


            {queue && (

                <>

                    {/* Queue Summary Cards */}

                    <div className="dev3-stats-grid">

                        <div className="dev3-stat-card total">

                            <h3>Total Tokens</h3>

                            <h1>{queue.totalTokens}</h1>

                        </div>


                        <div className="dev3-stat-card booked">

                            <h3>Booked</h3>

                            <h1>{queue.booked}</h1>

                        </div>


                        <div className="dev3-stat-card ready">

                            <h3>Ready</h3>

                            <h1>{queue.ready}</h1>

                        </div>


                        <div className="dev3-stat-card called">

                            <h3>Called</h3>

                            <h1>{queue.called}</h1>

                        </div>


                        <div className="dev3-stat-card in-service">

                            <h3>In Service</h3>

                            <h1>{queue.inService}</h1>

                        </div>


                        <div className="dev3-stat-card completed">

                            <h3>Completed</h3>

                            <h1>{queue.completed}</h1>

                        </div>

                    </div>


                    {/* Live Token Table */}

                    <div className="card dev3-queue-table-card">

                        <h2>Live Token Details</h2>

                        <div className="dev3-table-wrapper">

                            <table className="table dev3-queue-table">

                                <thead>

                                    <tr>

                                        <th>Token ID</th>
                                        <th>Token Number</th>
                                        <th>Service ID</th>
                                        <th>Counter ID</th>
                                        <th>Source</th>
                                        <th>Priority</th>
                                        <th>Status</th>
                                        <th>Issued Time</th>

                                    </tr>

                                </thead>

                                <tbody>

                                    {queue.tokens?.length > 0 ? (

                                        queue.tokens.map((token) => (

                                            <tr key={token.id}>

                                                <td>{token.id}</td>

                                                <td className="dev3-token-text">
                                                    {token.tokenNumber}
                                                </td>

                                                <td>{token.serviceId}</td>

                                                <td>
                                                    {token.counterId ?? "Not Assigned"}
                                                </td>

                                                <td>{token.source}</td>

                                                <td>{token.priorityTier}</td>

                                                <td>

                                                    <span
                                                        className={`dev3-status ${token.status}`}
                                                    >
                                                        {token.status}
                                                    </span>

                                                </td>

                                                <td>

                                                    {token.issuedAt
                                                        ? new Date(
                                                            token.issuedAt
                                                        ).toLocaleTimeString()
                                                        : "--"}

                                                </td>

                                            </tr>

                                        ))

                                    ) : (

                                        <tr>

                                            <td
                                                colSpan="8"
                                                className="dev3-no-tokens"
                                            >
                                                No tokens available
                                            </td>

                                        </tr>

                                    )}

                                </tbody>

                            </table>

                        </div>

                    </div>

                </>

            )}

        </div>

    );
};

export default LiveQueueBoardPage;