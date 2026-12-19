

// =============================================================================
// DEVELOPER 3 - STARTER PAGE: Staff Walk-In & Counter Dispatch Console (/staff)
// Replace this stub component with your form, state (useState/useEffect), and display cards.
// Shared CSS classes (.card, .btn, .table, .grid-2, .form-control) are in src/styles/main.css.
// =============================================================================
import { useState, useEffect, useCallback } from "react";
import { Link, useSearchParams } from "react-router-dom";
import { tokenApi } from "../api/tokenApi.js";
import { dispatchApi } from "../api/dispatchApi.js";
import { queueApi } from "../api/queueApi.js";
import "../dev3.css";

const StaffConsolePage = () => {

    const [searchParams] = useSearchParams();

    const tenantId = Number(searchParams.get("tenantId") || 1);
    const branchId = Number(searchParams.get("branchId") || 1);

    const [counterId, setCounterId] = useState(1);
    const [serviceId, setServiceId] = useState(1);
    const [serviceCode, setServiceCode] = useState("GEN");
    const [customerId, setCustomerId] = useState(6);

    const [queue, setQueue] = useState(null);
    const [currentToken, setCurrentToken] = useState(null);
    const [walkInToken, setWalkInToken] = useState(null);

    const [message, setMessage] = useState("");
    const [error, setError] = useState("");
    const [queueError, setQueueError] = useState("");
    const [loading, setLoading] = useState(false);


    // 1. Fetch live queue details
    const fetchQueue = useCallback(async () => {

        try {

            const data = await queueApi.getLiveQueue(
                branchId,
                tenantId
            );

            setQueue(data);
            setQueueError("");

        } catch (error) {

            setQueueError(
                "Unable to fetch queue details"
            );

        }

    }, [branchId, tenantId]);


    // Automatically refresh queue every 5 seconds
    useEffect(() => {

        fetchQueue();

        const interval = setInterval(fetchQueue, 5000);

        return () => clearInterval(interval);

    }, [fetchQueue]);


    // Restore active token for selected counter
    useEffect(() => {

        if (!queue) return;

        const activeToken = queue.tokens?.find(
            (token) =>
                Number(token.counterId) === Number(counterId) &&
                (
                    token.status === "CALLED" ||
                    token.status === "IN_SERVICE"
                )
        );

        setCurrentToken(activeToken || null);

    }, [queue, counterId]);


    // 2. Book walk-in token
    const handleWalkInBooking = async (event) => {

        event.preventDefault();

        setLoading(true);
        setMessage("");
        setError("");
        setWalkInToken(null);

        try {

            const bookingData = {
                tenantId,
                branchId,
                serviceId: Number(serviceId),
                customerId: Number(customerId),
                serviceCode: serviceCode.trim(),
                source: "WALK_IN"
            };

            let data = await tokenApi.bookToken(
                bookingData
            );

            setWalkInToken(data);

            // Mark arrival if walk-in token is BOOKED
            if (data.status === "BOOKED") {

                data = await tokenApi.markArrival(
                    data.id,
                    tenantId
                );

                setWalkInToken(data);
            }

            setMessage(
                `Walk-in token ${data.tokenNumber} created successfully!`
            );

        } catch (error) {

            setError(
                error.response?.data?.message ||
                "Unable to complete walk-in booking"
            );

        } finally {

            await fetchQueue();
            setLoading(false);

        }
    };


    // 3. Call next customer
    const handleCallNext = async () => {

        if (currentToken) return;

        setLoading(true);
        setMessage("");
        setError("");

        try {

            const data = await dispatchApi.callNext(
                Number(counterId),
                tenantId,
                branchId,
                Number(serviceId)
            );

            if (!data || !data.id) {

                setMessage("No waiting tokens available");
                return;

            }

            setCurrentToken(data);

            setMessage(
                `Token ${data.tokenNumber} called successfully!`
            );

        } catch (error) {

            setError(
                error.response?.data?.message ||
                "Unable to call next token"
            );

        } finally {

            await fetchQueue();
            setLoading(false);

        }
    };


    // 4. Start service
    const handleStartService = async () => {

        if (!currentToken ||
            currentToken.status !== "CALLED") return;

        setLoading(true);
        setMessage("");
        setError("");

        try {

            const data = await dispatchApi.startService(
                currentToken.id,
                tenantId
            );

            setCurrentToken(data);

            setMessage(
                `Service started for ${data.tokenNumber}`
            );

        } catch (error) {

            setError(
                error.response?.data?.message ||
                "Unable to start service"
            );

        } finally {

            await fetchQueue();
            setLoading(false);

        }
    };


    // 5. Complete service
    const handleCompleteService = async () => {

        if (!currentToken ||
            currentToken.status !== "IN_SERVICE") return;

        setLoading(true);
        setMessage("");
        setError("");

        try {

            const tokenNumber = currentToken.tokenNumber;

            await dispatchApi.completeService(
                currentToken.id,
                tenantId
            );

            setCurrentToken(null);

            setMessage(
                `Service completed for ${tokenNumber}`
            );

        } catch (error) {

            setError(
                error.response?.data?.message ||
                "Unable to complete service"
            );

        } finally {

            await fetchQueue();
            setLoading(false);

        }
    };


    return (

        <div className="dev3-staff-page">

            {/* Page Header */}

            <div className="dev3-queue-header">

                <div>

                    <h1>Staff Counter Console</h1>

                    <p>
                        Manage walk-in customers, dispatch
                        tokens and counter operations.
                    </p>

                </div>

                <button
                    className="btn dev3-refresh-btn"
                    onClick={fetchQueue}
                    disabled={loading}
                >
                    Refresh Queue
                </button>

            </div>


            {/* Navigation */}

            <div className="dev3-navigation">

                <Link to={`/booking?tenantId=${tenantId}&branchId=${branchId}`}>
                    Online Booking
                </Link>

                <Link to={`/queue?tenantId=${tenantId}&branchId=${branchId}`}>
                    Live Queue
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

            </div>


            {/* Messages */}

            {message && (
                <div className="dev3-success">
                    {message}
                </div>
            )}

            {error && (
                <div className="dev3-error">
                    {error}
                </div>
            )}

            {queueError && (
                <div className="dev3-error">
                    {queueError}
                </div>
            )}


            {/* Queue Statistics */}

            {queue && (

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

            )}


            {/* Counter Configuration */}

            <div className="card dev3-counter-config">

                <h2>Counter Configuration</h2>

                <div className="dev3-config-grid">

                    <div>

                        <label>Counter ID</label>

                        <input
                            className="form-control"
                            type="number"
                            min="1"
                            value={counterId}
                            onChange={(e) =>
                                setCounterId(e.target.value)
                            }
                            disabled={loading}
                        />

                    </div>

                    <div>

                        <label>Service ID</label>

                        <input
                            className="form-control"
                            type="number"
                            min="1"
                            value={serviceId}
                            onChange={(e) =>
                                setServiceId(e.target.value)
                            }
                            disabled={loading}
                        />

                    </div>

                    <div>

                        <label>Service Code</label>

                        <input
                            className="form-control"
                            type="text"
                            value={serviceCode}
                            onChange={(e) =>
                                setServiceCode(e.target.value)
                            }
                            disabled={loading}
                        />

                    </div>

                </div>

            </div>


            <div className="grid-2">

                {/* Walk-In Booking */}

                <div className="card dev3-walkin-card">

                    <h2>Walk-In Token Booking</h2>

                    <p>
                        Generate tokens for customers
                        visiting the branch directly.
                    </p>

                    <form onSubmit={handleWalkInBooking}>

                        <label>Customer ID</label>

                        <input
                            className="form-control"
                            type="number"
                            min="1"
                            value={customerId}
                            onChange={(e) =>
                                setCustomerId(e.target.value)
                            }
                            required
                        />


                        <label>Service ID</label>

                        <input
                            className="form-control"
                            type="number"
                            value={serviceId}
                            readOnly
                        />


                        <label>Service Code</label>

                        <input
                            className="form-control"
                            type="text"
                            value={serviceCode}
                            readOnly
                        />


                        <label>Booking Source</label>

                        <input
                            className="form-control"
                            value="WALK_IN"
                            readOnly
                        />


                        <button
                            className="btn dev3-primary-btn"
                            type="submit"
                            disabled={
                                loading ||
                                Number(serviceId) < 1 ||
                                !serviceCode.trim()
                            }
                        >

                            {loading
                                ? "Please wait..."
                                : "Generate Walk-In Token"}

                        </button>

                    </form>


                    {/* Generated Walk-In Ticket */}

                    {walkInToken && (

                        <div className="dev3-walkin-ticket">

                            <p>Generated Token</p>

                            <h1>{walkInToken.tokenNumber}</h1>

                            <p>
                                Recovery PIN:
                                {" "}{walkInToken.recoveryPin}
                            </p>

                            <p>
                                Status:

                                <span
                                    className={`dev3-status ${walkInToken.status}`}
                                >
                                    {walkInToken.status}
                                </span>

                            </p>

                        </div>

                    )}

                </div>


                {/* Counter Dispatch Console */}

                <div className="card dev3-dispatch-card">

                    <h2>Counter Dispatch Console</h2>

                    <div className="dev3-counter-label">

                        Counter {counterId}

                    </div>


                    {!currentToken ? (

                        <div className="dev3-empty-ticket">

                            <h3>No Active Token</h3>

                            <p>
                                Click Call Next Token to
                                serve the next customer.
                            </p>

                        </div>

                    ) : (

                        <>

                            <div className="dev3-token-number">

                                <p>Current Token</p>

                                <h1>
                                    {currentToken.tokenNumber}
                                </h1>

                            </div>


                            <div className="dev3-ticket-details">

                                <p>
                                    <strong>Token ID:</strong>
                                    {" "}{currentToken.id}
                                </p>

                                <p>
                                    <strong>Customer ID:</strong>
                                    {" "}{currentToken.customerId}
                                </p>

                                <p>
                                    <strong>Service ID:</strong>
                                    {" "}{currentToken.serviceId}
                                </p>

                                <p>
                                    <strong>Counter ID:</strong>
                                    {" "}{currentToken.counterId}
                                </p>

                                <p>
                                    <strong>Source:</strong>
                                    {" "}{currentToken.source}
                                </p>

                                <p>
                                    <strong>Priority:</strong>
                                    {" "}{currentToken.priorityTier}
                                </p>

                                <p>
                                    <strong>Status:</strong>

                                    <span
                                        className={`dev3-status ${currentToken.status}`}
                                    >
                                        {currentToken.status}
                                    </span>

                                </p>

                            </div>

                        </>

                    )}


                    {/* Dispatch Action Buttons */}

                    <div className="dev3-dispatch-actions">

                        <button
                            className="btn dev3-call-btn"
                            onClick={handleCallNext}
                            disabled={
                                loading ||
                                !queue ||
                                !!queueError ||
                                !!currentToken ||
                                Number(counterId) < 1 ||
                                Number(serviceId) < 1
                            }
                        >
                            Call Next Token
                        </button>


                        <button
                            className="btn dev3-start-btn"
                            onClick={handleStartService}
                            disabled={
                                loading ||
                                !currentToken ||
                                currentToken.status !== "CALLED"
                            }
                        >
                            Start Service
                        </button>


                        <button
                            className="btn dev3-complete-btn"
                            onClick={handleCompleteService}
                            disabled={
                                loading ||
                                !currentToken ||
                                currentToken.status !== "IN_SERVICE"
                            }
                        >
                            Complete Service
                        </button>

                    </div>

                </div>

            </div>


            {/* Live Queue Table */}

            <div className="card dev3-queue-table-card dev3-staff-table">

                <h2>Live Queue Details</h2>

                <div className="dev3-table-wrapper">

                    <table className="table dev3-queue-table">

                        <thead>

                            <tr>
                                <th>Token ID</th>
                                <th>Token Number</th>
                                <th>Customer ID</th>
                                <th>Service ID</th>
                                <th>Counter ID</th>
                                <th>Source</th>
                                <th>Priority</th>
                                <th>Status</th>
                            </tr>

                        </thead>

                        <tbody>

                            {queue?.tokens?.length > 0 ? (

                                queue.tokens.map((token) => (

                                    <tr key={token.id}>

                                        <td>{token.id}</td>

                                        <td className="dev3-token-text">
                                            {token.tokenNumber}
                                        </td>

                                        <td>{token.customerId}</td>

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

                                    </tr>

                                ))

                            ) : (

                                <tr>

                                    <td
                                        colSpan="8"
                                        className="dev3-no-tokens"
                                    >
                                        {queue
                                            ? "No tokens available"
                                            : "Queue data unavailable"}
                                    </td>

                                </tr>

                            )}

                        </tbody>

                    </table>

                </div>

            </div>

        </div>

    );
};

export default StaffConsolePage;